package dao;

import java.sql.Connection;
import java.sql.SQLException;

import util.DatabaseConnection;

public abstract class BaseDAO {

    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().createConnection();
    }
}
