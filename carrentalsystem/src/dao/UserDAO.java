package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.User;
import util.PasswordUtil;

public class UserDAO extends BaseDAO {

    public Optional<User> authenticate(String username, String rawPassword) throws SQLException {
        String sql = """
                SELECT user_id, username, password_hash, role, full_name, email, phone, active, created_at
                FROM users
                WHERE username = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    User user = mapUser(resultSet);
                    if (user.isActive() && PasswordUtil.matches(rawPassword, user.getPasswordHash())) {
                        return Optional.of(user);
                    }
                }
            }
        }
        return Optional.empty();
    }

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = """
                SELECT user_id, username, password_hash, role, full_name, email, phone, active, created_at
                FROM users
                ORDER BY created_at DESC
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
        }

        return users;
    }

    public User getUserById(int userId) throws SQLException {
        String sql = """
                SELECT user_id, username, password_hash, role, full_name, email, phone, active, created_at
                FROM users
                WHERE user_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }
        }
        return null;
    }

    public void updateUser(User user) throws SQLException {
        try (Connection connection = getConnection()) {
            updateUser(connection, user);
        }
    }

    public void updateUser(Connection connection, User user) throws SQLException {
        String sql = """
                UPDATE users
                SET username = ?, role = ?, full_name = ?, email = ?, phone = ?, active = ?
                WHERE user_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getRole());
            statement.setString(3, user.getFullName());
            statement.setString(4, user.getEmail());
            statement.setString(5, user.getPhone());
            statement.setBoolean(6, user.isActive());
            statement.setInt(7, user.getUserId());
            statement.executeUpdate();
        }

        if (user.getPasswordHash() != null && !user.getPasswordHash().isBlank()) {
            updatePassword(connection, user.getUserId(), user.getPasswordHash());
        }
    }

    public int insertUser(Connection connection, User user, String rawPassword) throws SQLException {
        String sql = """
                INSERT INTO users (username, password_hash, role, full_name, email, phone, active)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, PasswordUtil.hashPassword(rawPassword));
            statement.setString(3, user.getRole());
            statement.setString(4, user.getFullName());
            statement.setString(5, user.getEmail());
            statement.setString(6, user.getPhone());
            statement.setBoolean(7, user.isActive());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        throw new SQLException("User could not be created.");
    }

    public void updatePassword(Connection connection, int userId, String rawPassword) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, PasswordUtil.hashPassword(rawPassword));
            statement.setInt(2, userId);
            statement.executeUpdate();
        }
    }

    public void deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        }
    }

    public boolean usernameExists(String username, Integer excludeUserId) throws SQLException {
        String sql = excludeUserId == null
                ? "SELECT 1 FROM users WHERE username = ?"
                : "SELECT 1 FROM users WHERE username = ? AND user_id <> ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            if (excludeUserId != null) {
                statement.setInt(2, excludeUserId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean emailExists(String email, Integer excludeUserId) throws SQLException {
        String sql = excludeUserId == null
                ? "SELECT 1 FROM users WHERE email = ?"
                : "SELECT 1 FROM users WHERE email = ? AND user_id <> ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            if (excludeUserId != null) {
                statement.setInt(2, excludeUserId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getInt("user_id"),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("role"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getBoolean("active"),
                resultSet.getTimestamp("created_at").toLocalDateTime());
    }
}
