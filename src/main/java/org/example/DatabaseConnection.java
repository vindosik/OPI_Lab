package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/safemap";

    private static final String USER = "root";
    private static final String PASSWORD = "root";

    private static Connection connection;

    public static Connection getConnection() {

        if (connection == null) {

            try {
                connection = DriverManager.getConnection(
                        URL,
                        USER,
                        PASSWORD
                );

                System.out.println("Database connected successfully!");

            } catch (SQLException e) {

                System.out.println("Database connection error: " + e.getMessage());
            }
        }

        return connection;
    }

    public static void closeConnection() {

        if (connection != null) {

            try {
                connection.close();
                System.out.println("Database connection closed.");

            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}