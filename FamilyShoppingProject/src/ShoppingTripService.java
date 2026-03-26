/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ameer
 */
import java.sql.*;

public class ShoppingTripService {
    private final Connection conn;

    public ShoppingTripService(Connection conn) {
        this.conn = conn;
    }

 
    public int insertShoppingTrip(int userId, Date tripDate) {
        String sql = "INSERT INTO shopping_trips (user_id, trip_date) VALUES (?, ?) RETURNING trip_id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, tripDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("trip_id");
            }
        } catch (SQLException e) {
            System.out.println("Insert failed: " + e.getMessage());
        }
        return -1;
    }
}
