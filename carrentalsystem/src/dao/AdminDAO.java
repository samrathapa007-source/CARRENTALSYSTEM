package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import model.Admin;
import model.User;

public class AdminDAO extends BaseDAO {

    private final UserDAO userDAO = new UserDAO();

    public void saveAdminAccount(User user, Admin admin, String rawPassword) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (user.getUserId() == 0) {
                    user.setRole("ADMIN");
                    user.setActive(true);
                    int userId = userDAO.insertUser(connection, user, rawPassword);
                    user.setUserId(userId);
                    admin.setUserId(userId);
                    insertAdmin(connection, admin);
                } else {
                    userDAO.updateUser(connection, user);
                    admin.setUserId(user.getUserId());
                    upsertAdmin(connection, admin);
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

    public Admin getAdminByUserId(int userId) throws SQLException {
        String sql = """
                SELECT a.admin_id, a.user_id, a.access_level, u.full_name, u.username
                FROM admins a
                JOIN users u ON u.user_id = a.user_id
                WHERE a.user_id = ?
                """;
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAdmin(resultSet);
                }
            }
        }
        return null;
    }

    public Integer getAdminIdByUserId(int userId) throws SQLException {
        Admin admin = getAdminByUserId(userId);
        return admin == null ? null : admin.getAdminId();
    }

    private void insertAdmin(Connection connection, Admin admin) throws SQLException {
        String sql = """
                INSERT INTO admins (user_id, access_level)
                VALUES (?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, admin.getUserId());
            statement.setString(2, admin.getAccessLevel());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    admin.setAdminId(generatedKeys.getInt(1));
                }
            }
        }
    }

    private void upsertAdmin(Connection connection, Admin admin) throws SQLException {
        String checkSql = "SELECT admin_id FROM admins WHERE user_id = ?";
        try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {
            checkStatement.setInt(1, admin.getUserId());
            try (ResultSet resultSet = checkStatement.executeQuery()) {
                if (resultSet.next()) {
                    admin.setAdminId(resultSet.getInt("admin_id"));
                }
            }
        }

        if (admin.getAdminId() == 0) {
            insertAdmin(connection, admin);
            return;
        }

        String updateSql = "UPDATE admins SET access_level = ? WHERE admin_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
            statement.setString(1, admin.getAccessLevel());
            statement.setInt(2, admin.getAdminId());
            statement.executeUpdate();
        }
    }

    private Admin mapAdmin(ResultSet resultSet) throws SQLException {
        Admin admin = new Admin();
        admin.setAdminId(resultSet.getInt("admin_id"));
        admin.setUserId(resultSet.getInt("user_id"));
        admin.setAccessLevel(resultSet.getString("access_level"));
        admin.setFullName(resultSet.getString("full_name"));
        admin.setUsername(resultSet.getString("username"));
        return admin;
    }
}
