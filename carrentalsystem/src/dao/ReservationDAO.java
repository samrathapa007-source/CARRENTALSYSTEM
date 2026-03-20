package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import model.PricingPlan;
import model.Reservation;
import model.Vehicle;

public class ReservationDAO extends BaseDAO {

    public List<Reservation> getAllReservations() throws SQLException {
        return getReservations(baseReservationQuery("") + " ORDER BY r.created_at DESC", null);
    }

    public List<Reservation> getReservationsForCustomer(int customerId) throws SQLException {
        return getReservations(
                baseReservationQuery("WHERE r.customer_id = ?") + " ORDER BY r.created_at DESC",
                customerId);
    }

    public List<Reservation> getReservationHistoryForCustomer(int customerId) throws SQLException {
        return getReservations(
                baseReservationQuery("WHERE r.customer_id = ? AND r.status IN ('CANCELLED', 'COMPLETED')")
                        + " ORDER BY r.created_at DESC",
                customerId);
    }

    public List<Reservation> getPendingDocumentReservations() throws SQLException {
        return getReservations(
                baseReservationQuery(
                        "WHERE r.status IN ('PENDING', 'CONFIRMED') AND r.documents_verified = FALSE")
                        + " ORDER BY r.pickup_date",
                null);
    }

    public List<Reservation> getReservationsReadyForCheckout() throws SQLException {
        return getReservations(
                baseReservationQuery(
                        "WHERE r.status = 'CONFIRMED' AND r.documents_verified = TRUE AND COALESCE(pay.status, 'PENDING') = 'COMPLETED'")
                        + " ORDER BY r.pickup_date",
                null);
    }

    public List<Reservation> getCheckedOutReservations() throws SQLException {
        return getReservations(
                baseReservationQuery("WHERE r.status = 'CHECKED_OUT'") + " ORDER BY r.updated_at DESC",
                null);
    }

    public Reservation findById(int reservationId) throws SQLException {
        List<Reservation> reservations = getReservations(
                baseReservationQuery("WHERE r.reservation_id = ?"),
                reservationId);
        return reservations.isEmpty() ? null : reservations.get(0);
    }

    public void createReservation(int customerId, int vehicleId, LocalDate pickupDate, LocalDate returnDate, String notes)
            throws SQLException {
        if (pickupDate == null || returnDate == null || returnDate.isBefore(pickupDate)) {
            throw new SQLException("Please provide a valid rental period.");
        }

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                Vehicle vehicle = loadVehicle(connection, vehicleId);
                if (vehicle == null || !vehicle.isActive()) {
                    throw new SQLException("Selected vehicle was not found.");
                }
                if (!"AVAILABLE".equalsIgnoreCase(vehicle.getAvailabilityStatus())) {
                    throw new SQLException("Selected vehicle is not available right now.");
                }
                if (hasOverlappingReservation(connection, vehicleId, pickupDate, returnDate)) {
                    throw new SQLException("Selected vehicle already has a reservation in that period.");
                }

                PricingPlan pricingPlan = loadPricingPlan(connection, vehicle.getPricingPlanId());
                if (pricingPlan == null || !pricingPlan.isActive()) {
                    throw new SQLException("Pricing plan is not available for the selected vehicle.");
                }

                BigDecimal totalAmount = calculateTotal(pricingPlan, pickupDate, returnDate);
                int reservationId = insertReservation(
                        connection,
                        customerId,
                        vehicleId,
                        vehicle.getPricingPlanId(),
                        pickupDate,
                        returnDate,
                        totalAmount,
                        notes);
                insertPendingPayment(connection, reservationId, totalAmount);
                updateVehicleAvailability(connection, vehicleId, "RESERVED", vehicle.getConditionStatus());

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void cancelReservationByCustomer(int reservationId, int customerId) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                Reservation reservation = findByIdForUpdate(connection, reservationId, customerId);
                if (reservation == null) {
                    throw new SQLException("Reservation was not found.");
                }
                if ("CHECKED_OUT".equals(reservation.getStatus()) || "COMPLETED".equals(reservation.getStatus())) {
                    throw new SQLException("This reservation can no longer be cancelled.");
                }
                changeReservationStatus(connection, reservationId, "CANCELLED");
                updateVehicleAvailability(connection, reservation.getVehicleId(), "AVAILABLE", reservation.getVehicleConditionIn());
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void updateReservationStatus(int reservationId, String status) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                Reservation reservation = findByIdForUpdate(connection, reservationId, null);
                if (reservation == null) {
                    throw new SQLException("Reservation was not found.");
                }
                changeReservationStatus(connection, reservationId, status);
                if ("CANCELLED".equalsIgnoreCase(status)) {
                    updateVehicleAvailability(connection, reservation.getVehicleId(), "AVAILABLE", reservation.getVehicleConditionIn());
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void verifyDocuments(int reservationId, String note) throws SQLException {
        String sql = """
                UPDATE reservations
                SET documents_verified = TRUE,
                    checkout_notes = CONCAT(COALESCE(checkout_notes, ''), ?)
                WHERE reservation_id = ?
                """;
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            String noteText = (note == null || note.isBlank()) ? "" : "Document verification: " + note + System.lineSeparator();
            statement.setString(1, noteText);
            statement.setInt(2, reservationId);
            statement.executeUpdate();
        }
    }

    public void checkOutVehicle(int reservationId, int staffId, String conditionOut, String notes) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                Reservation reservation = findByIdForUpdate(connection, reservationId, null);
                if (reservation == null) {
                    throw new SQLException("Reservation was not found.");
                }
                if (!reservation.isDocumentsVerified()) {
                    throw new SQLException("Customer documents must be verified before check-out.");
                }
                if (!"CONFIRMED".equalsIgnoreCase(reservation.getStatus())) {
                    throw new SQLException("Only confirmed reservations can be checked out.");
                }

                String sql = """
                        UPDATE reservations
                        SET status = 'CHECKED_OUT',
                            checked_out_by = ?,
                            vehicle_condition_out = ?,
                            checkout_notes = ?,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE reservation_id = ?
                        """;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, staffId);
                    statement.setString(2, conditionOut);
                    statement.setString(3, notes);
                    statement.setInt(4, reservationId);
                    statement.executeUpdate();
                }

                updateVehicleAvailability(connection, reservation.getVehicleId(), "RENTED", conditionOut);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void checkInVehicle(int reservationId, int staffId, String conditionIn, String notes) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                Reservation reservation = findByIdForUpdate(connection, reservationId, null);
                if (reservation == null) {
                    throw new SQLException("Reservation was not found.");
                }
                if (!"CHECKED_OUT".equalsIgnoreCase(reservation.getStatus())) {
                    throw new SQLException("Only checked-out reservations can be checked in.");
                }

                String sql = """
                        UPDATE reservations
                        SET status = 'COMPLETED',
                            checked_in_by = ?,
                            vehicle_condition_in = ?,
                            checkin_notes = ?,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE reservation_id = ?
                        """;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, staffId);
                    statement.setString(2, conditionIn);
                    statement.setString(3, notes);
                    statement.setInt(4, reservationId);
                    statement.executeUpdate();
                }

                updateVehicleAvailability(connection, reservation.getVehicleId(), "AVAILABLE", conditionIn);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private List<Reservation> getReservations(String sql, Integer parameter) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) {
                statement.setInt(1, parameter);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reservations.add(mapReservation(resultSet));
                }
            }
        }
        return reservations;
    }

    private String baseReservationQuery(String whereClause) {
        return """
                SELECT r.reservation_id, r.reservation_code, r.customer_id, r.vehicle_id, r.pricing_plan_id,
                       r.pickup_date, r.return_date, r.total_amount, r.status, r.documents_verified,
                       r.reservation_notes, r.vehicle_condition_out, r.vehicle_condition_in,
                       r.checkout_notes, r.checkin_notes, r.checked_out_by, r.checked_in_by, r.created_at,
                       u.full_name AS customer_name,
                       CONCAT(v.brand, ' ', v.model, ' (', v.registration_number, ')') AS vehicle_display_name,
                       p.plan_name AS pricing_plan_name,
                       COALESCE(pay.status, 'PENDING') AS payment_status
                FROM reservations r
                JOIN customers c ON c.customer_id = r.customer_id
                JOIN users u ON u.user_id = c.user_id
                JOIN vehicles v ON v.vehicle_id = r.vehicle_id
                JOIN pricing_plans p ON p.pricing_plan_id = r.pricing_plan_id
                LEFT JOIN payments pay ON pay.reservation_id = r.reservation_id
                %s
                """.formatted(whereClause);
    }

    private Reservation mapReservation(ResultSet resultSet) throws SQLException {
        Reservation reservation = new Reservation();
        reservation.setReservationId(resultSet.getInt("reservation_id"));
        reservation.setReservationCode(resultSet.getString("reservation_code"));
        reservation.setCustomerId(resultSet.getInt("customer_id"));
        reservation.setCustomerName(resultSet.getString("customer_name"));
        reservation.setVehicleId(resultSet.getInt("vehicle_id"));
        reservation.setVehicleDisplayName(resultSet.getString("vehicle_display_name"));
        reservation.setPricingPlanId(resultSet.getInt("pricing_plan_id"));
        reservation.setPricingPlanName(resultSet.getString("pricing_plan_name"));
        reservation.setPickupDate(resultSet.getDate("pickup_date").toLocalDate());
        reservation.setReturnDate(resultSet.getDate("return_date").toLocalDate());
        reservation.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        reservation.setStatus(resultSet.getString("status"));
        reservation.setPaymentStatus(resultSet.getString("payment_status"));
        reservation.setDocumentsVerified(resultSet.getBoolean("documents_verified"));
        reservation.setReservationNotes(resultSet.getString("reservation_notes"));
        reservation.setVehicleConditionOut(resultSet.getString("vehicle_condition_out"));
        reservation.setVehicleConditionIn(resultSet.getString("vehicle_condition_in"));
        reservation.setCheckoutNotes(resultSet.getString("checkout_notes"));
        reservation.setCheckinNotes(resultSet.getString("checkin_notes"));
        reservation.setCheckedOutBy((Integer) resultSet.getObject("checked_out_by"));
        reservation.setCheckedInBy((Integer) resultSet.getObject("checked_in_by"));
        reservation.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
        return reservation;
    }

    private Reservation findByIdForUpdate(Connection connection, int reservationId, Integer customerId) throws SQLException {
        String sql = customerId == null
                ? "SELECT reservation_id, reservation_code, customer_id, vehicle_id, pricing_plan_id, pickup_date, return_date, total_amount, status, documents_verified, reservation_notes, vehicle_condition_out, vehicle_condition_in, checkout_notes, checkin_notes, checked_out_by, checked_in_by, created_at FROM reservations WHERE reservation_id = ? FOR UPDATE"
                : "SELECT reservation_id, reservation_code, customer_id, vehicle_id, pricing_plan_id, pickup_date, return_date, total_amount, status, documents_verified, reservation_notes, vehicle_condition_out, vehicle_condition_in, checkout_notes, checkin_notes, checked_out_by, checked_in_by, created_at FROM reservations WHERE reservation_id = ? AND customer_id = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reservationId);
            if (customerId != null) {
                statement.setInt(2, customerId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Reservation reservation = new Reservation();
                    reservation.setReservationId(resultSet.getInt("reservation_id"));
                    reservation.setReservationCode(resultSet.getString("reservation_code"));
                    reservation.setCustomerId(resultSet.getInt("customer_id"));
                    reservation.setVehicleId(resultSet.getInt("vehicle_id"));
                    reservation.setPricingPlanId(resultSet.getInt("pricing_plan_id"));
                    reservation.setPickupDate(resultSet.getDate("pickup_date").toLocalDate());
                    reservation.setReturnDate(resultSet.getDate("return_date").toLocalDate());
                    reservation.setTotalAmount(resultSet.getBigDecimal("total_amount"));
                    reservation.setStatus(resultSet.getString("status"));
                    reservation.setDocumentsVerified(resultSet.getBoolean("documents_verified"));
                    reservation.setReservationNotes(resultSet.getString("reservation_notes"));
                    reservation.setVehicleConditionOut(resultSet.getString("vehicle_condition_out"));
                    reservation.setVehicleConditionIn(resultSet.getString("vehicle_condition_in"));
                    reservation.setCheckoutNotes(resultSet.getString("checkout_notes"));
                    reservation.setCheckinNotes(resultSet.getString("checkin_notes"));
                    reservation.setCheckedOutBy((Integer) resultSet.getObject("checked_out_by"));
                    reservation.setCheckedInBy((Integer) resultSet.getObject("checked_in_by"));
                    return reservation;
                }
            }
        }
        return null;
    }

    private Vehicle loadVehicle(Connection connection, int vehicleId) throws SQLException {
        String sql = """
                SELECT v.vehicle_id, v.pricing_plan_id, p.plan_name, p.daily_rate,
                       v.registration_number, v.brand, v.model, v.category, v.model_year,
                       v.transmission, v.fuel_type, v.seating_capacity, v.mileage, v.color,
                       v.availability_status, v.condition_status, v.active
                FROM vehicles v
                JOIN pricing_plans p ON p.pricing_plan_id = v.pricing_plan_id
                WHERE v.vehicle_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vehicleId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Vehicle vehicle = new Vehicle();
                    vehicle.setVehicleId(resultSet.getInt("vehicle_id"));
                    vehicle.setPricingPlanId(resultSet.getInt("pricing_plan_id"));
                    vehicle.setPricingPlanName(resultSet.getString("plan_name"));
                    vehicle.setDailyRate(resultSet.getBigDecimal("daily_rate"));
                    vehicle.setRegistrationNumber(resultSet.getString("registration_number"));
                    vehicle.setBrand(resultSet.getString("brand"));
                    vehicle.setModel(resultSet.getString("model"));
                    vehicle.setCategory(resultSet.getString("category"));
                    vehicle.setModelYear(resultSet.getInt("model_year"));
                    vehicle.setTransmission(resultSet.getString("transmission"));
                    vehicle.setFuelType(resultSet.getString("fuel_type"));
                    vehicle.setSeatingCapacity(resultSet.getInt("seating_capacity"));
                    vehicle.setMileage(resultSet.getInt("mileage"));
                    vehicle.setColor(resultSet.getString("color"));
                    vehicle.setAvailabilityStatus(resultSet.getString("availability_status"));
                    vehicle.setConditionStatus(resultSet.getString("condition_status"));
                    vehicle.setActive(resultSet.getBoolean("active"));
                    return vehicle;
                }
            }
        }
        return null;
    }

    private PricingPlan loadPricingPlan(Connection connection, int pricingPlanId) throws SQLException {
        String sql = """
                SELECT pricing_plan_id, plan_name, daily_rate, weekly_discount, monthly_discount,
                       security_deposit, late_fee_per_day, description, active
                FROM pricing_plans
                WHERE pricing_plan_id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pricingPlanId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    PricingPlan pricingPlan = new PricingPlan();
                    pricingPlan.setPricingPlanId(resultSet.getInt("pricing_plan_id"));
                    pricingPlan.setPlanName(resultSet.getString("plan_name"));
                    pricingPlan.setDailyRate(resultSet.getBigDecimal("daily_rate"));
                    pricingPlan.setWeeklyDiscount(resultSet.getBigDecimal("weekly_discount"));
                    pricingPlan.setMonthlyDiscount(resultSet.getBigDecimal("monthly_discount"));
                    pricingPlan.setSecurityDeposit(resultSet.getBigDecimal("security_deposit"));
                    pricingPlan.setLateFeePerDay(resultSet.getBigDecimal("late_fee_per_day"));
                    pricingPlan.setDescription(resultSet.getString("description"));
                    pricingPlan.setActive(resultSet.getBoolean("active"));
                    return pricingPlan;
                }
            }
        }
        return null;
    }

    private boolean hasOverlappingReservation(Connection connection, int vehicleId, LocalDate pickupDate, LocalDate returnDate)
            throws SQLException {
        String sql = """
                SELECT 1
                FROM reservations
                WHERE vehicle_id = ?
                  AND status IN ('PENDING', 'CONFIRMED', 'CHECKED_OUT')
                  AND NOT (return_date < ? OR pickup_date > ?)
                LIMIT 1
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vehicleId);
            statement.setDate(2, Date.valueOf(pickupDate));
            statement.setDate(3, Date.valueOf(returnDate));
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private int insertReservation(Connection connection, int customerId, int vehicleId, int pricingPlanId, LocalDate pickupDate,
            LocalDate returnDate, BigDecimal totalAmount, String notes) throws SQLException {
        String sql = """
                INSERT INTO reservations (
                    reservation_code, customer_id, vehicle_id, pricing_plan_id, pickup_date,
                    return_date, total_amount, status, documents_verified, reservation_notes
                ) VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING', FALSE, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, generateReservationCode());
            statement.setInt(2, customerId);
            statement.setInt(3, vehicleId);
            statement.setInt(4, pricingPlanId);
            statement.setDate(5, Date.valueOf(pickupDate));
            statement.setDate(6, Date.valueOf(returnDate));
            statement.setBigDecimal(7, totalAmount);
            statement.setString(8, notes);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        throw new SQLException("Reservation could not be created.");
    }

    private void insertPendingPayment(Connection connection, int reservationId, BigDecimal amount) throws SQLException {
        String sql = """
                INSERT INTO payments (reservation_id, amount, payment_method, status, remarks)
                VALUES (?, ?, 'UNPAID', 'PENDING', 'Awaiting customer payment.')
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reservationId);
            statement.setBigDecimal(2, amount);
            statement.executeUpdate();
        }
    }

    private void updateVehicleAvailability(Connection connection, int vehicleId, String availabilityStatus, String conditionStatus)
            throws SQLException {
        String sql = """
                UPDATE vehicles
                SET availability_status = ?, condition_status = ?
                WHERE vehicle_id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, availabilityStatus);
            statement.setString(2, conditionStatus == null || conditionStatus.isBlank() ? "Updated" : conditionStatus);
            statement.setInt(3, vehicleId);
            statement.executeUpdate();
        }
    }

    private void changeReservationStatus(Connection connection, int reservationId, String status) throws SQLException {
        String sql = "UPDATE reservations SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE reservation_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, reservationId);
            statement.executeUpdate();
        }
    }

    private BigDecimal calculateTotal(PricingPlan pricingPlan, LocalDate pickupDate, LocalDate returnDate) {
        long rentalDays = Math.max(1, ChronoUnit.DAYS.between(pickupDate, returnDate));
        BigDecimal baseAmount = pricingPlan.getDailyRate().multiply(BigDecimal.valueOf(rentalDays));
        BigDecimal discountPercentage = BigDecimal.ZERO;

        if (rentalDays >= 30) {
            discountPercentage = pricingPlan.getMonthlyDiscount();
        } else if (rentalDays >= 7) {
            discountPercentage = pricingPlan.getWeeklyDiscount();
        }

        BigDecimal multiplier = BigDecimal.ONE.subtract(
                discountPercentage.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));

        return baseAmount.multiply(multiplier)
                .add(pricingPlan.getSecurityDeposit())
                .setScale(2, RoundingMode.HALF_UP);
    }

    private String generateReservationCode() {
        return "RSV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
