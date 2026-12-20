package com.newgen.loan.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//  Manages database connections using JDBC.
public class DBConnection {

    static {
        try {
            Class.forName(DBConfig.getDriver());
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found! Ensure mysql-connector-j jar is on the classpath.");
        }
    }

    private DBConnection() {}

    /**
        Establishes a database connection.
        @return database connection
        @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DBConfig.getUrl(),
                DBConfig.getUser(),
                DBConfig.getPassword()
        );
    }

    /**
     Tests database connectivity.
     @return true if connection succeeds, false otherwise
     */ 
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
}
