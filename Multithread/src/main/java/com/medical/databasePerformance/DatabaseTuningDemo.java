package com.medical.databasePerformance;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DatabaseTuningDemo {
    public static void main(String[] args) throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/testdb");
        config.setUsername("postgres");
        config.setPassword("Jestinod98661");
        config.setMaximumPoolSize(10); // tuning point

        try (HikariDataSource ds = new HikariDataSource(config)) {
            try (Connection conn = ds.getConnection()) {
                long start = System.nanoTime();
                try (PreparedStatement stmt = conn.prepareStatement(
                        "SELECT * FROM users WHERE email = ?")) {
                    stmt.setString(1, "john@example.com");
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        System.out.println("User: " + rs.getString("name"));
                    }
                }
                long end = System.nanoTime();
                System.out.println("Query execution took: " + (end - start) / 1_000_000 + " ms");
            }
        }
    }
}
