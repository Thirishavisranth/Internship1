package dao;
import config.DBConnection;
import modules.Booking;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import java.sql.*;
import java.util.*;
public class BookingDaoImpl implements BookingDao{
    private static final Logger logger = LogManager.getLogger(BookingDaoImpl.class);
    @Override
    public int addBooking(Booking b) throws Exception{
        try (Connection conn = DBConnection.getConnection()) {
        	
            if (!exists(conn, "hbs.M_D_USERS", "user_id", b.getUser_id()))
                throw new Exception("Invalid user_id");
            if (!exists(conn, "hbs.M_D_HOTELS", "hotel_id", b.getHotel_id()))
                throw new Exception("Invalid hotel_id");
            if (!exists(conn, "hbs.M_D_ROOMS", "room_id", b.getRoom_id()))
                throw new Exception("Invalid room_id");
            if (b.getCheck_in_date() == null || b.getCheck_out_date() == null)
                throw new Exception("Check-in and Check-out dates required");
            if (b.getCheck_out_date().before(b.getCheck_in_date()))
                throw new Exception("Check-out cannot be before Check-in");
            String sql = "INSERT INTO hbs.M_D_BOOKINGS (user_id, hotel_id, room_id, check_in_date, check_out_date, total_members, total_amount, status, created_at) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, GETDATE())";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
                ps.setInt(1, b.getUser_id());
                ps.setInt(2, b.getHotel_id());
                ps.setInt(3, b.getRoom_id());
                ps.setDate(4, b.getCheck_in_date());
                ps.setDate(5, b.getCheck_out_date());
                ps.setInt(6, b.getTotal_members());
                ps.setBigDecimal(7, b.getTotal_amount());
                ps.setString(8, b.getStatus() != null ? b.getStatus() : "PENDING");
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }
    private boolean exists(Connection conn, String table, String column, int id) throws SQLException {
        String q = "SELECT COUNT(*) FROM " + table + " WHERE " + column + "=? AND is_deleted=0";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
    @Override
    public List<Booking> getAllBookings() throws Exception {
        List<Booking> list = new ArrayList<>();
        String sql ="select \r\n"
        		+ "b.booking_id,u.full_name,h.hotel_name,r.room_type,r.room_number,r.floor_number,b.check_in_date,b.check_out_date,b.total_amount,b.total_members,b.status,b.ratings,b.is_deleted,b.created_at,b.updated_at\r\n"
        		+ "from hbs.M_D_BOOKINGS b \r\n"
        		+ "join hbs.M_D_USERS u\r\n"
        		+ "on b.user_id =u.user_id\r\n"
        		+ "join hbs.M_D_HOTELS h on\r\n"
        		+ "b.hotel_id=h.hotel_id\r\n"
        		+ "join hbs.M_D_ROOMS r on b.room_id=r.room_id\r\n"
        		+ "ORDER BY b.booking_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapJoinBooking(rs));
        }
        logger.info("DAO: fetched bookings count=" + list.size());
        return list;
    }
    @Override
    public Booking getBookingById(int bookingId) throws Exception {
        String sql = "SELECT * FROM hbs.M_D_BOOKINGS bWHERE booking_id=? AND is_deleted=0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBooking(rs);
        }
        return null;
    }
    @Override
    public boolean updateBooking(Booking b) throws Exception{
        String sql = "UPDATE hbs.M_D_BOOKINGS SET status=?, ratings=?, total_amount=?, updated_at=GETDATE() WHERE booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getStatus());
            if (b.getRatings() != null) ps.setInt(2, b.getRatings()); else ps.setNull(2, Types.INTEGER);
            ps.setBigDecimal(3, b.getTotal_amount());
            ps.setInt(4, b.getBooking_id());
            return ps.executeUpdate() > 0;
        }
    }
    @Override
    public boolean deleteBooking(int id) throws Exception{
        String sql = "UPDATE hbs.M_D_BOOKINGS SET is_deleted=1, updated_at=GETDATE() WHERE booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
    @Override
    public boolean restoreBooking(int id) throws Exception{
        String sql = "UPDATE hbs.M_D_BOOKINGS SET is_deleted=0, updated_at=GETDATE() WHERE booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
    private Booking mapBooking(ResultSet rs) throws SQLException{
        Booking b = new Booking();
        b.setBooking_id(rs.getInt("booking_id"));
        b.setUser_id(rs.getInt("user_id"));
        b.setHotel_id(rs.getInt("hotel_id"));
        b.setRoom_id(rs.getInt("room_id"));
        b.setPayment_id(rs.getInt("payment_id"));
        b.setCheck_in_date(rs.getDate("check_in_date"));
        b.setCheck_out_date(rs.getDate("check_out_date"));
        b.setTotal_members(rs.getInt("total_members"));
        b.setTotal_amount(rs.getBigDecimal("total_amount"));
        b.setStatus(rs.getString("status"));
        b.setRatings(rs.getInt("ratings"));
        b.setIs_deleted(rs.getBoolean("is_deleted"));
        b.setCreated_at(rs.getTimestamp("created_at"));
        b.setUpdated_at(rs.getTimestamp("updated_at"));
        return b;
    }
    
    private Booking mapJoinBooking(ResultSet rs) throws SQLException{
    	
//    	b.booking_id,u.full_name,h.hotel_name,r.room_type,r.room_number,r.floor_number,b.check_in_date,
//    	b.check_out_date,b.total_amount,b.total_members,b.status,b.ratings,b.created_at
        Booking b = new Booking();
        b.setBooking_id(rs.getInt("booking_id"));
        b.setFull_name(rs.getString("full_name"));
        b.setHotel_name(rs.getString("hotel_name"));
        b.setRoom_type(rs.getString("room_type"));
        b.setRoom_number(rs.getInt("room_number"));
        b.setFloor_number(rs.getInt("floor_number"));
        b.setCheck_in_date(rs.getDate("check_in_date"));
        b.setCheck_out_date(rs.getDate("check_out_date"));
        b.setTotal_members(rs.getInt("total_members"));
        b.setTotal_amount(rs.getBigDecimal("total_amount"));
        b.setStatus(rs.getString("status"));
        b.setRatings(rs.getInt("ratings"));
        b.setIs_deleted(rs.getBoolean("is_deleted"));
        b.setCreated_at(rs.getTimestamp("created_at"));
        b.setUpdated_at(rs.getTimestamp("updated_at"));
        return b;
    }
}
