package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.SystemSetting;

public class SettingsDAO extends BaseDAO {

    public List<SystemSetting> getAllSettings() throws SQLException {
        List<SystemSetting> settings = new ArrayList<>();
        String sql = "SELECT setting_key, setting_value, description FROM system_settings ORDER BY setting_key";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                settings.add(new SystemSetting(
                        resultSet.getString("setting_key"),
                        resultSet.getString("setting_value"),
                        resultSet.getString("description")));
            }
        }

        return settings;
    }

    public void saveSetting(SystemSetting setting) throws SQLException {
        String sql = """
                INSERT INTO system_settings (setting_key, setting_value, description)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    setting_value = VALUES(setting_value),
                    description = VALUES(description)
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, setting.getSettingKey());
            statement.setString(2, setting.getSettingValue());
            statement.setString(3, setting.getDescription());
            statement.executeUpdate();
        }
    }
}
