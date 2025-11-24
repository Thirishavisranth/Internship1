package dao;
import config.DBConnection;
import java.sql.*;
import modules.Payment;
public class PaymentDao{
    public int createPayment(Payment p) throws Exception {
    	String sql =
    	        "INSERT INTO hbs.M_D_PAYMENTS " +
    	        "(booking_id, payment_mode, transaction_id, amount_paid, payment_status) " +
    	        "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (p.getBooking_id() == null) ps.setNull(1, Types.INTEGER);
            else ps.setInt(1, p.getBooking_id());
            ps.setString(2, p.getPayment_mode());
            ps.setString(3, p.getTransaction_id());
            ps.setDouble(4, p.getAmount_paid());
            ps.setString(5, p.getPayment_status());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }
    public void updateBookingWithPayment(int bookingId, int paymentId) throws Exception {
    	String sql =
    	        "UPDATE hbs.M_D_BOOKINGS " +
    	        "SET payment_id = ?, status = 'BOOKED', updated_at = GETDATE() " +
    	        "WHERE booking_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            ps.setInt(2, bookingId);
            ps.executeUpdate();
        }
    }
    public void markRoomBooked(int roomId) throws Exception {
    	String sql =
    	        "UPDATE hbs.M_D_ROOMS " +
    	        "SET availability_status = 'BOOKED' " +
    	        "WHERE room_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.executeUpdate();
        }
    }
}
