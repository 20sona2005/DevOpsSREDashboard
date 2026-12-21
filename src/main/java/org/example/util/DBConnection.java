package org.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static Connection connection;

    public static Connection getConnection() {

        try {
            if (connection == null || connection.isClosed()) {

                String hostname = PropertyUtil.getPropertyString("hostname");
                String port = PropertyUtil.getPropertyString("port");
                String database = PropertyUtil.getPropertyString("database");
                String username = PropertyUtil.getPropertyString("username");
                String password = PropertyUtil.getPropertyString("password");

                String url = "JDBC:mysql://" + hostname + ":" + port + "/" + database;

                connection = DriverManager.getConnection(url, username, password);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database connection failed", e);
        }

        return connection;
    }
}
