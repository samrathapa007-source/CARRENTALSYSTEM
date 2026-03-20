package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Staff;
import model.User;

public class StaffDAO extends BaseDAO {

    private final UserDAO userDAO = new UserDAO();

    public void saveStaffAccount(User user, Staff staff, String rawPassword) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (user.getUserId() == 0) {
                    user.setRole("STAFF");
                    user.setActive(true);
                    int userId = userDAO.insertUser(connection, user, rawPassword);
                    user.setUserId(userId);
                    staff.setUserId(userId);
                    insertStaff(connection, staff);
                } else {
                    userDAO.updateUser(connection, user);
                    staff.setUserId(user.getUserId());
                    upsertStaff(connection, staff);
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

    public List<Staff> getAllStaff() throws SQLException {
        List<Staff> staffMembers = new ArrayList<>();
        String sql = """
                SELECT s.staff_id, s.user_id, s.position, s.hire_date, s.notes,
                       u.full_name, u.username, u.email, u.phone, u.active
                FROM staff s
                JOIN users u ON u.user_id = s.user_id
                ORDER BY u.full_name
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                staffMembers.add(mapStaff(resultSet));
            }
        }

        return staffMembers;
    }

    public Staff getStaffByUserId(int userId) throws SQLException {
        String sql = """
                SELECT s.staff_id, s.user_id, s.position, s.hire_date, s.notes,
                       u.full_name, u.username, u.email, u.phone, u.active
                FROM staff s
                JOIN users u ON u.user_id = s.user_id
                WHERE s.user_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapStaff(resultSet);
                }
            }
        }
        return null;
    }

    public Integer getStaffIdByUserId(int userId) throws SQLException {
        Staff staff = getStaffByUserId(userId);
        return staff == null ? null : staff.getStaffId();
    }

    private void insertStaff(Connection connection, Staff staff) throws SQLException {
        String sql = """
                INSERT INTO staff (user_id, position, hire_date, notes)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, staff.getUserId());
            statement.setString(2, staff.getPosition());
            statement.setDate(3, Date.valueOf(staff.getHireDate()));
            statement.setString(4, staff.getNotes());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    staff.setStaffId(generatedKeys.getInt(1));
                }
            }
        }
    }

    private void upsertStaff(Connection connection, Staff staff) throws SQLException {
        String checkSql = "SELECT staff_id FROM staff WHERE user_id = ?";
        try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {
            checkStatement.setInt(1, staff.getUserId());
            try (ResultSet resultSet = checkStatement.executeQuery()) {
                if (resultSet.next()) {
                    staff.setStaffId(resultSet.getInt("staff_id"));
                }
            }
        }

        if (staff.getStaffId() == 0) {
            insertStaff(connection, staff);
            return;
        }

        String updateSql = """
                UPDATE staff
                SET position = ?, hire_date = ?, notes = ?
                WHERE staff_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
            statement.setString(1, staff.getPosition());
            statement.setDate(2, Date.valueOf(staff.getHireDate()));
            statement.setString(3, staff.getNotes());
            statement.setInt(4, staff.getStaffId());
            statement.executeUpdate();
        }
    }

    private Staff mapStaff(ResultSet resultSet) throws SQLException {
        Staff staff = new Staff();
        staff.setStaffId(resultSet.getInt("staff_id"));
        staff.setUserId(resultSet.getInt("user_id"));
        staff.setPosition(resultSet.getString("position"));
        staff.setHireDate(resultSet.getDate("hire_date").toLocalDate());
        staff.setNotes(resultSet.getString("notes"));
        staff.setFullName(resultSet.getString("full_name"));
        staff.setUsername(resultSet.getString("username"));
        staff.setEmail(resultSet.getString("email"));
        staff.setPhone(resultSet.getString("phone"));
        staff.setActive(resultSet.getBoolean("active"));
        return staff;
    }
}
