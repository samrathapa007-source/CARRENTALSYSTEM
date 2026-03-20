package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

import model.Customer;
import model.User;

public class CustomerDAO extends BaseDAO {

    private final UserDAO userDAO = new UserDAO();

    public void registerCustomer(User user, Customer customer, String rawPassword) throws SQLException {
        saveCustomerAccount(user, customer, rawPassword);
    }

    public void saveCustomerAccount(User user, Customer customer, String rawPassword) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (user.getUserId() == 0) {
                    user.setRole("CUSTOMER");
                    user.setActive(true);
                    int userId = userDAO.insertUser(connection, user, rawPassword);
                    user.setUserId(userId);
                    customer.setUserId(userId);
                    insertCustomer(connection, customer);
                } else {
                    userDAO.updateUser(connection, user);
                    customer.setUserId(user.getUserId());
                    upsertCustomer(connection, customer);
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

    public Customer getCustomerByUserId(int userId) throws SQLException {
        String sql = """
                SELECT c.customer_id, c.user_id, u.full_name, u.username, u.email, u.phone,
                       c.address, c.license_number, c.date_of_birth, c.loyalty_points
                FROM customers c
                JOIN users u ON u.user_id = c.user_id
                WHERE c.user_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapCustomer(resultSet);
                }
            }
        }
        return null;
    }

    public Customer getCustomerById(int customerId) throws SQLException {
        String sql = """
                SELECT c.customer_id, c.user_id, u.full_name, u.username, u.email, u.phone,
                       c.address, c.license_number, c.date_of_birth, c.loyalty_points
                FROM customers c
                JOIN users u ON u.user_id = c.user_id
                WHERE c.customer_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapCustomer(resultSet);
                }
            }
        }
        return null;
    }

    private void insertCustomer(Connection connection, Customer customer) throws SQLException {
        String sql = """
                INSERT INTO customers (user_id, address, license_number, date_of_birth, loyalty_points)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, customer.getUserId());
            statement.setString(2, customer.getAddress());
            setNullableString(statement, 3, customer.getLicenseNumber());
            if (customer.getDateOfBirth() != null) {
                statement.setDate(4, Date.valueOf(customer.getDateOfBirth()));
            } else {
                statement.setDate(4, null);
            }
            statement.setInt(5, customer.getLoyaltyPoints());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    customer.setCustomerId(generatedKeys.getInt(1));
                }
            }
        }
    }

    private void upsertCustomer(Connection connection, Customer customer) throws SQLException {
        String checkSql = "SELECT customer_id FROM customers WHERE user_id = ?";
        try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {
            checkStatement.setInt(1, customer.getUserId());
            try (ResultSet resultSet = checkStatement.executeQuery()) {
                if (resultSet.next()) {
                    customer.setCustomerId(resultSet.getInt("customer_id"));
                }
            }
        }

        if (customer.getCustomerId() == 0) {
            insertCustomer(connection, customer);
            return;
        }

        String updateSql = """
                UPDATE customers
                SET address = ?, license_number = ?, date_of_birth = ?, loyalty_points = ?
                WHERE customer_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
            statement.setString(1, customer.getAddress());
            setNullableString(statement, 2, customer.getLicenseNumber());
            if (customer.getDateOfBirth() != null) {
                statement.setDate(3, Date.valueOf(customer.getDateOfBirth()));
            } else {
                statement.setDate(3, null);
            }
            statement.setInt(4, customer.getLoyaltyPoints());
            statement.setInt(5, customer.getCustomerId());
            statement.executeUpdate();
        }
    }

    private Customer mapCustomer(ResultSet resultSet) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(resultSet.getInt("customer_id"));
        customer.setUserId(resultSet.getInt("user_id"));
        customer.setFullName(resultSet.getString("full_name"));
        customer.setUsername(resultSet.getString("username"));
        customer.setEmail(resultSet.getString("email"));
        customer.setPhone(resultSet.getString("phone"));
        customer.setAddress(resultSet.getString("address"));
        customer.setLicenseNumber(normalizeOptionalText(resultSet.getString("license_number")));
        Date dateOfBirth = resultSet.getDate("date_of_birth");
        customer.setDateOfBirth(dateOfBirth == null ? null : dateOfBirth.toLocalDate());
        customer.setLoyaltyPoints(resultSet.getInt("loyalty_points"));
        return customer;
    }

    private void setNullableString(PreparedStatement statement, int parameterIndex, String value) throws SQLException {
        String normalizedValue = normalizeOptionalText(value);
        if (normalizedValue == null) {
            statement.setNull(parameterIndex, Types.VARCHAR);
            return;
        }
        statement.setString(parameterIndex, normalizedValue);
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String normalizedValue = value.trim();
        return normalizedValue.isBlank() ? null : normalizedValue;
    }
}
