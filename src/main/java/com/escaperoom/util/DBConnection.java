package com.escaperoom.util;

import java.sql.*;

public class DBConnection {
    private static final String URL =
    System.getenv("DB_URL");

private static final String USER =
    System.getenv("DB_USER");

private static final String PASSWORD =
    System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); 
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver missing", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
