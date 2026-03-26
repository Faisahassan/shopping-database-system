/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StoreService {
    private final Connection conn;

    public StoreService(Connection conn) {
        this.conn = conn;
    }

    public boolean insertStore(String name, int addressId) {
    String sql1 = "INSERT INTO stores (name) VALUES (?) RETURNING store_id";
    String sql2 = "INSERT INTO store_address (store_id, address_id) VALUES (?, ?)";

    try (PreparedStatement ps1 = conn.prepareStatement(sql1)) {
        ps1.setString(1, name);

        try (ResultSet rs = ps1.executeQuery()) {
            if (!rs.next()) {
                System.out.println("Insert failed: no store_id returned.");
                return false;
            }

            int storeId = rs.getInt(1);

            try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                ps2.setInt(1, storeId);
                ps2.setInt(2, addressId);
                ps2.executeUpdate();
            }

            return true;
        }
    } catch (SQLException e) {
        System.out.println("Insert failed: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}


    public double getTotalSpentByStoreName(String name) {
        String sql =
                "SELECT COALESCE(SUM(pi.total_price), 0) AS total_spent " +
                "FROM purchase_items pi " +
                "JOIN stores s ON s.store_id = pi.store_id " +
                "WHERE s.name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("total_spent");
            }
        } catch (SQLException e) {
            System.out.println("Query failed: " + e.getMessage());
        }
        return 0.0;
    }
}
