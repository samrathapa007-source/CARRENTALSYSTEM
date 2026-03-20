package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Vehicle;

public class VehicleDAO extends BaseDAO {

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = baseVehicleQuery("") + " ORDER BY v.brand, v.model";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                vehicles.add(mapVehicle(resultSet));
            }
        }

        return vehicles;
    }

    public List<Vehicle> getAvailableVehicles(String searchTerm) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        StringBuilder sql = new StringBuilder(baseVehicleQuery("""
                WHERE v.active = TRUE
                  AND v.availability_status = 'AVAILABLE'
                """));

        boolean hasSearch = searchTerm != null && !searchTerm.isBlank();
        if (hasSearch) {
            sql.append("""
                     AND (
                        LOWER(v.brand) LIKE ?
                        OR LOWER(v.model) LIKE ?
                        OR LOWER(v.category) LIKE ?
                        OR LOWER(v.registration_number) LIKE ?
                     )
                    """);
        }
        sql.append(" ORDER BY v.brand, v.model");

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            if (hasSearch) {
                String pattern = "%" + searchTerm.toLowerCase().trim() + "%";
                statement.setString(1, pattern);
                statement.setString(2, pattern);
                statement.setString(3, pattern);
                statement.setString(4, pattern);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    vehicles.add(mapVehicle(resultSet));
                }
            }
        }

        return vehicles;
    }

    public Vehicle findById(int vehicleId) throws SQLException {
        String sql = baseVehicleQuery("WHERE v.vehicle_id = ?");
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vehicleId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapVehicle(resultSet);
                }
            }
        }
        return null;
    }

    public void saveVehicle(Vehicle vehicle) throws SQLException {
        if (vehicle.getVehicleId() == 0) {
            insertVehicle(vehicle);
        } else {
            updateVehicle(vehicle);
        }
    }

    public void deleteVehicle(int vehicleId) throws SQLException {
        String sql = "DELETE FROM vehicles WHERE vehicle_id = ?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vehicleId);
            statement.executeUpdate();
        }
    }

    public void updateVehicleStatus(int vehicleId, String availabilityStatus, String conditionStatus) throws SQLException {
        String sql = """
                UPDATE vehicles
                SET availability_status = ?, condition_status = ?
                WHERE vehicle_id = ?
                """;
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, availabilityStatus);
            statement.setString(2, conditionStatus);
            statement.setInt(3, vehicleId);
            statement.executeUpdate();
        }
    }

    private void insertVehicle(Vehicle vehicle) throws SQLException {
        String sql = """
                INSERT INTO vehicles (
                    pricing_plan_id, registration_number, brand, model, category,
                    model_year, transmission, fuel_type, seating_capacity, mileage,
                    color, availability_status, condition_status, active
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindVehicle(statement, vehicle);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    vehicle.setVehicleId(generatedKeys.getInt(1));
                }
            }
        }
    }

    private void updateVehicle(Vehicle vehicle) throws SQLException {
        String sql = """
                UPDATE vehicles
                SET pricing_plan_id = ?, registration_number = ?, brand = ?, model = ?, category = ?,
                    model_year = ?, transmission = ?, fuel_type = ?, seating_capacity = ?, mileage = ?,
                    color = ?, availability_status = ?, condition_status = ?, active = ?
                WHERE vehicle_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindVehicle(statement, vehicle);
            statement.setInt(15, vehicle.getVehicleId());
            statement.executeUpdate();
        }
    }

    private void bindVehicle(PreparedStatement statement, Vehicle vehicle) throws SQLException {
        statement.setInt(1, vehicle.getPricingPlanId());
        statement.setString(2, vehicle.getRegistrationNumber());
        statement.setString(3, vehicle.getBrand());
        statement.setString(4, vehicle.getModel());
        statement.setString(5, vehicle.getCategory());
        statement.setInt(6, vehicle.getModelYear());
        statement.setString(7, vehicle.getTransmission());
        statement.setString(8, vehicle.getFuelType());
        statement.setInt(9, vehicle.getSeatingCapacity());
        statement.setInt(10, vehicle.getMileage());
        statement.setString(11, vehicle.getColor());
        statement.setString(12, vehicle.getAvailabilityStatus());
        statement.setString(13, vehicle.getConditionStatus());
        statement.setBoolean(14, vehicle.isActive());
    }

    private String baseVehicleQuery(String whereClause) {
        return """
                SELECT v.vehicle_id, v.pricing_plan_id, p.plan_name, p.daily_rate,
                       v.registration_number, v.brand, v.model, v.category, v.model_year,
                       v.transmission, v.fuel_type, v.seating_capacity, v.mileage, v.color,
                       v.availability_status, v.condition_status, v.active
                FROM vehicles v
                JOIN pricing_plans p ON p.pricing_plan_id = v.pricing_plan_id
                %s
                """.formatted(whereClause);
    }

    private Vehicle mapVehicle(ResultSet resultSet) throws SQLException {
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
