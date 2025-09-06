package com.medical.perftuningdemo.db;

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
        config.setPassword("password");
        config.setMaximumPoolSize(10);

        try (HikariDataSource ds = new HikariDataSource(config)) {
            try (Connection conn = ds.getConnection()) {
                long start = System.nanoTime();

                try (PreparedStatement stmt = conn.prepareStatement(
                        "EXPLAIN ANALYZE SELECT * FROM users WHERE email = ?")) {
                    stmt.setString(1, "john@example.com");
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        System.out.println(rs.getString(1)); // query plan
                    }
                }

                long end = System.nanoTime();
                System.out.println("Execution took: " + (end - start) / 1_000_000 + " ms");
            }
        }
    }
}
