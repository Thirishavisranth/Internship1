package dao;

import config.DBConnection;

import java.sql.*;
import java.util.*;

public class ManagerBookingDao {
    public Integer getAssignedHotelId(int managerId) throws Exception {
        String sql = "SELECT hotel_id FROM hbs.M_D_USERS WHERE user_id=? AND role='MANAGER' AND is_deleted=0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int hid = rs.getInt("hotel_id");
                    return (rs.wasNull() ? null : hid);
                }
            }
        }
        return null;
    }

    public List<Map<String, Object>> listBookingsForManager(int hotelId) throws Exception {
        String sql =
                "SELECT b.booking_id, " +
                "       u.full_name AS customer_name, " +
                "       r.room_type, r.room_number, " +
                "       b.check_in_date, b.check_out_date, " +
                "       b.total_amount, b.status, b.is_deleted, " +
                "       ISNULL(p.payment_status,'PENDING') AS payment_status " +
                "FROM hbs.M_D_BOOKINGS b " +
                "JOIN hbs.M_D_ROOMS r ON b.room_id = r.room_id " +
                "JOIN hbs.M_D_USERS u ON b.user_id = u.user_id " +
                "LEFT JOIN hbs.M_D_PAYMENTS p ON p.booking_id = b.booking_id AND p.is_deleted = 0 " +
                "WHERE b.hotel_id = ? " +
                "ORDER BY b.created_at DESC";

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("booking_id", rs.getInt("booking_id"));
                    m.put("customer_name", rs.getString("customer_name"));
                    m.put("room_type", rs.getString("room_type"));
                    m.put("room_number", rs.getInt("room_number"));
                    m.put("check_in_date", rs.getDate("check_in_date"));
                    m.put("check_out_date", rs.getDate("check_out_date"));
                    m.put("amount", rs.getDouble("total_amount"));
                    m.put("payment_status", rs.getString("payment_status"));
                    m.put("status", rs.getString("status"));
                    m.put("is_deleted", rs.getBoolean("is_deleted"));
                    list.add(m);
                }
            }
        }
        return list;
    }

    public int updateStatusForManager(int hotelId, int bookingId, String newStatus) throws Exception {
        String sql =
                "UPDATE hbs.M_D_BOOKINGS " +
                "SET status = ?, updated_at = GETDATE() " +
                "WHERE booking_id = ? AND hotel_id = ? AND is_deleted = 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, bookingId);
            ps.setInt(3, hotelId);
            return ps.executeUpdate();
        }
    }
    
    public int deleteBookingForManager(int hotelId, int bookingId) throws Exception {
        String sql = "UPDATE hbs.M_D_BOOKINGS SET is_deleted = 1, updated_at = GETDATE() WHERE booking_id=? AND hotel_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setInt(2, hotelId);
            return ps.executeUpdate();
        }
    }

}
