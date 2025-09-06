package com.medical.goodAndBad;

import java.sql.*;

public class DatabasePerfExample {

    public static void main(String[] args) throws Exception {
        Connection conn = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/testdb", "postgres", "Jestinod98661");

        // BAD: Query inside loop (N+1 problem)
        for (int i = 1; i <= 10; i++) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM orders WHERE user_id = ?");
            ps.setInt(1, i);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                System.out.println("Order " + rs.getInt("id"));
            }
            rs.close();
            ps.close();
        }

        // GOOD: Fetch all at once
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM orders WHERE user_id IN (1,2,3,4,5,6,7,8,9,10)");
        while (rs.next()) {
            System.out.println("Order " + rs.getInt("id"));
        }
        rs.close();
        stmt.close();
        conn.close();
    }
}
