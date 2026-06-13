package com.studiobooking.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static String buildUrl() {
        String host = EnvConfig.get("DB_HOST", "localhost");
        String port = EnvConfig.get("DB_PORT", "3306");
        String dbName = EnvConfig.get("DB_NAME", "studio_booking_db");
        return String.format("jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true", host, port, dbName);
    }

    public static Connection getConnection() throws SQLException {
        String url = buildUrl();
        String username = EnvConfig.get("DB_USERNAME", "root");
        String password = EnvConfig.get("DB_PASSWORD", "");
        return DriverManager.getConnection(url, username, password);
    }
}
