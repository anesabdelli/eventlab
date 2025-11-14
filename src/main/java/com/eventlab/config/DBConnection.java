package com.eventlab.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static Connection connection = null;

    /**
     * Method to establish DB connection
     * @return the connection
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String dbName = "eventlab_db";
            String login = "root";
            String password = "";
            String url = "jdbc:mysql://localhost:3306/" + dbName;

            connection = DriverManager.getConnection(url, login, password);
            System.out.println("Connection established!");
        }
        return connection;
    }


    /**
     * Method to close the connection manually
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Connection closed gracefully.");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
