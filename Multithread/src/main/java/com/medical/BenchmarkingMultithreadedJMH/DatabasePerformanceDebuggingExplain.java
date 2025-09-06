package com.medical.BenchmarkingMultithreadedJMH;


import org.postgresql.ds.PGSimpleDataSource;

import java.sql.*;

public class DatabasePerformanceDebuggingExplain {

    public static void main(String[] args) throws Exception {

        // 1. Setup DataSource (PostgreSQL example)
        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setServerNames(new String[]{"localhost"}); // your DB host
        ds.setPortNumbers(new int[]{5432});           // your DB port
        ds.setDatabaseName("testdb");          // your DB name
        ds.setUser("postgres");                  // your DB user
        ds.setPassword("Jestinod98661");              // your DB password

        // 2. Run EXPLAIN ANALYZE
        try (Connection conn = ds.getConnection();
             Statement stmt = conn.createStatement()) {

            String sql = "EXPLAIN ANALYZE SELECT * FROM users WHERE email='john@example.com'";

            long start = System.nanoTime();

            try (ResultSet rs = stmt.executeQuery(sql)) {
                System.out.println("=== Query Plan ===");
                while (rs.next()) {
                    System.out.println(rs.getString(1));
                }
            }

            long end = System.nanoTime();
            System.out.println("\nExecution Time: " + (end - start) / 1_000_000 + " ms");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
