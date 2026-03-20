package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final DatabaseConnection INSTANCE = new DatabaseConnection();
    private final AppConfig config = AppConfig.getInstance();

    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            // The project still compiles without the connector; runtime setup is handled in README.
        }
    }

    public static DatabaseConnection getInstance() {
        return INSTANCE;
    }

    public Connection createConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getDbUrl(),
                config.getDbUser(),
                config.getDbPassword());
    }

    public boolean isConnectionAvailable() {
        try (Connection connection = createConnection()) {
            return connection.isValid(2);
        } catch (SQLException exception) {
            return false;
        }
    }
}
