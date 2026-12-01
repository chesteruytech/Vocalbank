package com.vocalbank.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/vocalbank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&yearIsDateType=false";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String url;
    private static String user;
    private static String password;

    static {
        loadConfig();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Add mysql-connector-j to your classpath.");
        }
    }

    private static void loadConfig() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException ignored) {
            // Fall back to classpath or defaults
            try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException ignored2) {
            }
        }

        url = System.getenv().getOrDefault("VOCALBANK_DB_URL", props.getProperty("db.url", DEFAULT_URL));
        user = System.getenv().getOrDefault("VOCALBANK_DB_USER", props.getProperty("db.user", DEFAULT_USER));
        password = System.getenv().getOrDefault("VOCALBANK_DB_PASS", props.getProperty("db.password", DEFAULT_PASSWORD));
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static String getUrl() {
        return url;
    }
}
