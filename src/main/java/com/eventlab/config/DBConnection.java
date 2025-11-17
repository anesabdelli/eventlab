package com.eventlab.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection manager
 * Loads configuration from .env file for security
 */
public class DBConnection {

    // Load .env file at class initialization
    private static final Dotenv dotenv;

    static {
        try {
            dotenv = Dotenv.configure()
                    .directory("./")
                    .load();  // ← Will throw exception if .env is missing
        } catch (Exception e) {
            throw new RuntimeException("Missing .env configuration file", e);
        }
    }

    // Load database credentials from .env - NO DEFAULTS!
    private static final String URL = getRequiredEnv("DB_URL");
    private static final String USER = getRequiredEnv("DB_USER");
    private static final String PASSWORD = getRequiredEnv("DB_PASSWORD");

    /**
     * Gets a required environment variable or throws exception
     *
     * @param key the environment variable name
     * @return the value
     * @throws RuntimeException if variable is missing
     */
    private static String getRequiredEnv(String key) {
        String value = dotenv.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException("Missing required environment variable: " + key);
        }
        return value;
    }

    /**
     * Establishes and returns a connection to the database
     *
     * @return Connection object to the database
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found", e);
        }
    }
}
