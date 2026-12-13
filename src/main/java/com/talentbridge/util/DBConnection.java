package com.talentbridge.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC connection helper.
 * <p>
 * This is a thread-safe static utility class for obtaining database connections.
 * All methods and fields are static; do not instantiate this class.
 * Update DB_URL / USER / PASSWORD to match your MySQL install.
 */
public class DBConnection {

    private static String DB_URL;
    private static String DB_USER;
    private static String DB_PASS;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            java.util.Properties props = new java.util.Properties();
            try (java.io.InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (input == null) {
                    throw new RuntimeException("Unable to find db.properties");
                }
                props.load(input);
                DB_URL = props.getProperty("db.url");
                DB_USER = props.getProperty("db.user");
                DB_PASS = props.getProperty("db.pass");
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found: com.mysql.cj.jdbc.Driver", e);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to load database properties", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}
