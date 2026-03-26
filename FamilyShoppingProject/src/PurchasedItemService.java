/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ameer
 */
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchasedItemService {

    private final Connection conn;

    public PurchasedItemService(Connection conn) {
        this.conn = conn;
    }

    public void insertPurchaseItem(int tripId, int storeId, String name,
            double totalPrice, int quantity, String category) {
        String sql
                = "INSERT INTO purchase_items (trip_id, store_id, name, total_price, quantity, category) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tripId);
            ps.setInt(2, storeId);
            ps.setString(3, name);
            ps.setDouble(4, totalPrice);
            ps.setInt(5, quantity);
            ps.setString(6, category);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Insert failed: " + e.getMessage());
        }
    }

    public List<String> getItemsByUserAndDate(int userId, Date date) {
        List<String> out = new ArrayList<>();
        String sql
                = "SELECT item_name, quantity, total_price, category, store_name "
                + "FROM vw_daily_user_purchases "
                + "WHERE user_id = ? AND trip_date = ? "
                + "ORDER BY store_name, item_name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getString("item_name")
                            + " | qty=" + rs.getInt("quantity")
                            + " | $" + rs.getDouble("total_price")
                            + " | " + rs.getString("category")
                            + " | " + rs.getString("store_name"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Report failed: " + e.getMessage());
        }
        return out;
    }

    public double getTotalSpentByUserAndDate(int userId, Date date) {
        String sql
                = "SELECT COALESCE(SUM(total_price), 0) AS total_spent "
                + "FROM vw_daily_user_purchases "
                + "WHERE user_id = ? AND trip_date = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_spent");
                }
            }
        } catch (SQLException e) {
            System.out.println("Report failed: " + e.getMessage());
        }
        return 0.0;
    }

   
    public int updateCategory(String oldName, String newName) {
    String sql = "UPDATE purchase_items SET category = ? WHERE category = ?";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, newName);
        ps.setString(2, oldName);
        return ps.executeUpdate();
    } catch (SQLException e) {
        System.out.println("Rename failed: " + e.getMessage());
    }
    return 0;
}


    

    public int deleteCategory(String categoryName) {
        String sql = "UPDATE purchase_items SET category = NULL WHERE category = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoryName);
            return ps.executeUpdate();  
        } catch (SQLException e) {
            System.out.println("Delete category failed: " + e.getMessage());
        }
        return 0;
    }
    
    public int deleteItemByName(String itemName) {
    String sql = "DELETE FROM purchase_items WHERE name = ?";

    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, itemName);
        return ps.executeUpdate(); 
    } catch (SQLException e) {
        System.out.println("Delete failed: " + e.getMessage());
    }
    return 0;
}


}
