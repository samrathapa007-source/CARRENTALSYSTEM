package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.Payment;

public class PaymentDAO extends BaseDAO {

    public List<Payment> getAllPayments() throws SQLException {
        return getPayments(basePaymentQuery("") + " ORDER BY pay.created_at DESC", null);
    }

    public List<Payment> getPaymentsForCustomer(int customerId) throws SQLException {
        return getPayments(basePaymentQuery("WHERE r.customer_id = ?") + " ORDER BY pay.created_at DESC", customerId);
    }

    public Payment findById(int paymentId) throws SQLException {
        List<Payment> payments = getPayments(basePaymentQuery("WHERE pay.payment_id = ?"), paymentId);
        return payments.isEmpty() ? null : payments.get(0);
    }

    public void submitCustomerPayment(int paymentId, String paymentMethod, String transactionReference, String remarks) throws SQLException {
        String sql = """
                UPDATE payments
                SET payment_method = ?, transaction_reference = ?, payment_date = CURRENT_TIMESTAMP, status = 'PENDING',
                    remarks = ?
                WHERE payment_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, paymentMethod);
            statement.setString(2, transactionReference);
            statement.setString(3, buildCustomerRemarks(remarks));
            statement.setInt(4, paymentId);
            statement.executeUpdate();
        }
    }

    public void verifyPayment(int paymentId, int adminId, String status, String remarks) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                Integer reservationId = null;
                String fetchSql = "SELECT reservation_id FROM payments WHERE payment_id = ? FOR UPDATE";
                try (PreparedStatement fetchStatement = connection.prepareStatement(fetchSql)) {
                    fetchStatement.setInt(1, paymentId);
                    try (ResultSet resultSet = fetchStatement.executeQuery()) {
                        if (resultSet.next()) {
                            reservationId = resultSet.getInt("reservation_id");
                        }
                    }
                }

                if (reservationId == null) {
                    throw new SQLException("Payment was not found.");
                }

                String paymentSql = """
                        UPDATE payments
                        SET status = ?, verified_by = ?, remarks = ?, payment_date = COALESCE(payment_date, CURRENT_TIMESTAMP)
                        WHERE payment_id = ?
                        """;
                try (PreparedStatement statement = connection.prepareStatement(paymentSql)) {
                    statement.setString(1, status);
                    statement.setInt(2, adminId);
                    statement.setString(3, remarks);
                    statement.setInt(4, paymentId);
                    statement.executeUpdate();
                }

                String reservationSql = """
                        UPDATE reservations
                        SET status = ?
                        WHERE reservation_id = ?
                          AND status NOT IN ('CANCELLED', 'COMPLETED', 'CHECKED_OUT')
                        """;
                try (PreparedStatement statement = connection.prepareStatement(reservationSql)) {
                    statement.setString(1, "COMPLETED".equalsIgnoreCase(status) ? "CONFIRMED" : "PENDING");
                    statement.setInt(2, reservationId);
                    statement.executeUpdate();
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

    private List<Payment> getPayments(String sql, Integer parameter) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) {
                statement.setInt(1, parameter);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    payments.add(mapPayment(resultSet));
                }
            }
        }
        return payments;
    }

    private String basePaymentQuery(String whereClause) {
        return """
                SELECT pay.payment_id, pay.reservation_id, pay.amount, pay.payment_method, pay.transaction_reference,
                       pay.payment_date, pay.status, pay.verified_by, pay.remarks, pay.created_at,
                       r.reservation_code, u.full_name AS customer_name, admin_user.full_name AS verified_by_name
                FROM payments pay
                JOIN reservations r ON r.reservation_id = pay.reservation_id
                JOIN customers c ON c.customer_id = r.customer_id
                JOIN users u ON u.user_id = c.user_id
                LEFT JOIN admins a ON a.admin_id = pay.verified_by
                LEFT JOIN users admin_user ON admin_user.user_id = a.user_id
                %s
                """.formatted(whereClause);
    }

    private Payment mapPayment(ResultSet resultSet) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(resultSet.getInt("payment_id"));
        payment.setReservationId(resultSet.getInt("reservation_id"));
        payment.setAmount(resultSet.getBigDecimal("amount"));
        payment.setPaymentMethod(resultSet.getString("payment_method"));
        payment.setTransactionReference(resultSet.getString("transaction_reference"));
        payment.setStatus(resultSet.getString("status"));
        payment.setRemarks(resultSet.getString("remarks"));
        payment.setReservationCode(resultSet.getString("reservation_code"));
        payment.setCustomerName(resultSet.getString("customer_name"));
        payment.setVerifiedBy((Integer) resultSet.getObject("verified_by"));
        payment.setVerifiedByName(resultSet.getString("verified_by_name"));

        if (resultSet.getTimestamp("payment_date") != null) {
            payment.setPaymentDate(resultSet.getTimestamp("payment_date").toLocalDateTime());
        }
        if (resultSet.getTimestamp("created_at") != null) {
            payment.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
        } else {
            payment.setCreatedAt(LocalDateTime.now());
        }
        return payment;
    }

    private String buildCustomerRemarks(String remarks) {
        String baseMessage = "Customer submitted payment for verification.";
        String trimmedRemarks = remarks == null ? "" : remarks.trim();
        String value = trimmedRemarks.isBlank()
                ? baseMessage
                : baseMessage + " Note: " + trimmedRemarks;
        return value.length() <= 255 ? value : value.substring(0, 255);
    }
}
