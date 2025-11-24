package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import modules.TicketData;
import modules.TicketData.Member;
public class BookingFormDao {
	public int createBookingPending(int userId, int hotelId, int roomId,Date checkIn, Date checkOut,int totalMembers, double totalAmount) throws Exception {

		String sql =
		        "INSERT INTO hbs.M_D_BOOKINGS "
		      + "(user_id, hotel_id, room_id, check_in_date, check_out_date, total_members, total_amount, status) "
		      + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING')";


		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setInt(1, userId);
			ps.setInt(2, hotelId);
			ps.setInt(3, roomId);
			ps.setDate(4, checkIn);
			ps.setDate(5, checkOut);
			ps.setInt(6, totalMembers);
			ps.setDouble(7, totalAmount);

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next())
					return rs.getInt(1);
			}
		}
		return -1;
	}

    public List<Map<String, Object>> getAvailableRoomTypes(int hotelId, Date checkIn, Date checkOut) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();

        String sql =
                "SELECT r.room_type, COUNT(r.room_id) AS available_count " +
                "FROM hbs.M_D_ROOMS r " +
                "WHERE r.hotel_id = ? AND r.is_deleted = 0 AND r.availability_status = 'AVAILABLE' " +
                "AND NOT EXISTS ( " +
                "SELECT 1 FROM hbs.M_D_BOOKINGS b " +
                "WHERE b.room_id = r.room_id " +
                "AND b.is_deleted = 0 " +
                "AND b.status IN ('BOOKED', 'PENDING') " +
                "AND ( " +
                "(? BETWEEN b.check_in_date AND b.check_out_date) " +
                "OR (? BETWEEN b.check_in_date AND b.check_out_date) " +
                "OR (b.check_in_date BETWEEN ? AND ?) " +
                "OR (b.check_out_date BETWEEN ? AND ?) " +   "   ) " +"  ) " +
                "GROUP BY r.room_type " +
                "ORDER BY r.room_type";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            ps.setDate(2, checkIn);
            ps.setDate(3, checkOut);
            ps.setDate(4, checkIn);
            ps.setDate(5, checkOut);
            ps.setDate(6, checkIn);
            ps.setDate(7, checkOut);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("room_type", rs.getString("room_type"));
                map.put("available_count", rs.getInt("available_count"));
                list.add(map);
            }
        }
        return list;
    }
    public List<Map<String, Object>> getAvailableRoomNumbers(int hotelId, String roomType, Date checkIn, Date checkOut) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql =
                "SELECT r.room_id, r.room_number, r.price_per_day " +
                "FROM hbs.M_D_ROOMS r " +
                "WHERE r.hotel_id = ? AND r.room_type = ? AND r.is_deleted = 0 AND r.availability_status = 'AVAILABLE' " +
                "AND NOT EXISTS ( " +
                "SELECT 1 FROM hbs.M_D_BOOKINGS b " + "WHERE b.room_id = r.room_id " + "AND b.is_deleted = 0 " +
                "AND (b.status = 'BOOKED' OR (b.status = 'PENDING' AND DATEDIFF(MINUTE, b.created_at, GETDATE()) <= 30))" + "AND ( " + "(? BETWEEN b.check_in_date AND b.check_out_date) " +
                "OR (? BETWEEN b.check_in_date AND b.check_out_date) " +
                "OR (b.check_in_date BETWEEN ? AND ?) " +
                "OR (b.check_out_date BETWEEN ? AND ?) " +") " + ") " + "ORDER BY r.room_number";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            ps.setString(2, roomType);
            ps.setDate(3, checkIn);
            ps.setDate(4, checkOut);
            ps.setDate(5, checkIn);
            ps.setDate(6, checkOut);
            ps.setDate(7, checkIn);
            ps.setDate(8, checkOut);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("room_id", rs.getInt("room_id"));
                map.put("room_number", rs.getInt("room_number"));
                map.put("price_per_day", rs.getDouble("price_per_day"));
                list.add(map);
            }
        }
        return list;
    }
    public List<Map<String, Object>> getBookingsByUser(String email) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql =
                "SELECT b.booking_id, b.check_in_date, b.check_out_date, b.total_amount, b.status,b.ratings,b.created_at," +
                "h.hotel_name, h.location, h.image_hash " +
                "FROM hbs.M_D_BOOKINGS b " +
                "JOIN hbs.M_D_HOTELS h ON b.hotel_id = h.hotel_id " +
                "JOIN hbs.M_D_USERS u ON b.user_id = u.user_id " +
                "WHERE u.email = ? AND b.is_deleted = 0 " +
                "ORDER BY b.created_at DESC";
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                Map<String,Object> map = new HashMap<>();
                map.put("booking_id", rs.getInt("booking_id"));
                map.put("hotel_name", rs.getString("hotel_name"));
                map.put("location", rs.getString("location"));
                map.put("ratings", rs.getObject("ratings"));
                map.put("created_at", rs.getTimestamp("created_at"));
                map.put("image_src", rs.getString("image_hash")); 
                map.put("check_in_date", rs.getDate("check_in_date"));
                map.put("check_out_date", rs.getDate("check_out_date"));
                map.put("total_amount", rs.getDouble("total_amount"));
                map.put("status", rs.getString("status"));
                list.add(map);
            }
        }
        return list;
    } 
    public TicketData getTicketCore(int bookingId) throws Exception {
    	String sql =
    	        "SELECT b.booking_id, b.check_in_date, b.check_out_date, b.total_amount, b.status, " +
    	        "b.total_members, " +
    	        "h.hotel_name, h.location, " +
    	        "p.payment_mode, p.transaction_id, p.payment_status " +
    	        "FROM hbs.M_D_BOOKINGS b " +
    	        "JOIN hbs.M_D_HOTELS h ON b.hotel_id = h.hotel_id " +
    	        "LEFT JOIN hbs.M_D_PAYMENTS p ON p.booking_id = b.booking_id AND p.is_deleted = 0 " +
    	        "WHERE b.booking_id = ? AND b.is_deleted = 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                TicketData t = new TicketData();
                t.booking_id    = rs.getInt("booking_id");
                t.check_in_date = rs.getDate("check_in_date");
                t.check_out_date= rs.getDate("check_out_date");
                t.total_amount  = rs.getDouble("total_amount");
                t.status        = rs.getString("status");
                t.total_members = rs.getInt("total_members");
                t.hotel_name    = rs.getString("hotel_name");
                t.location      = rs.getString("location");
                t.payment_mode  = rs.getString("payment_mode");
                t.transaction_id= rs.getString("transaction_id");
                t.payment_status= rs.getString("payment_status");
                return t;
            }
        }
    }
    public List<Member> getMembersByBooking(int bookingId) throws Exception {
        List<Member> list = new ArrayList<>();
        String sql =
                "SELECT full_name, age " +
                "FROM hbs.M_D_MEMBERS " +
                "WHERE booking_id = ? " +
                "ORDER BY member_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Member(
                        rs.getString("full_name"),
                        (Integer)rs.getObject("age")
                    ));
                }
            }
        }
        return list;
    }
    public int updateBookingStatus(int bookingId, String status) throws Exception {
    	String sql =
    	        "UPDATE hbs.M_D_BOOKINGS " + "SET status = ?, updated_at = GETDATE() "  + "WHERE booking_id = ? AND is_deleted = 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            return ps.executeUpdate();
        }
    }
    public Map<String, Object> getBookingById(int bookingId) throws Exception {
    	String sql =
    	        "SELECT booking_id, user_id, hotel_id, room_id, "
    	      + "check_in_date, check_out_date, total_members, total_amount, status "
    	      + "FROM hbs.M_D_BOOKINGS "
    	      + "WHERE booking_id = ? AND is_deleted = 0";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Map<String, Object> map = new HashMap<>();
                map.put("booking_id", rs.getInt("booking_id"));
                map.put("user_id", rs.getInt("user_id"));
                map.put("hotel_id", rs.getInt("hotel_id"));
                map.put("room_id", rs.getInt("room_id"));
                map.put("check_in_date", rs.getDate("check_in_date"));
                map.put("check_out_date", rs.getDate("check_out_date"));
                map.put("total_members", rs.getInt("total_members"));
                map.put("total_amount", rs.getDouble("total_amount"));
                map.put("status", rs.getString("status"));
                return map;
            }
        }
    }
    public void insertMembers(int bookingId, List<Map<String, Object>> members) throws Exception {
        if (members == null || members.isEmpty()) return;
        String sql =
                "INSERT INTO hbs.M_D_MEMBERS (booking_id, full_name, age) "
              + "VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Map<String, Object> m : members) {
                String name = Objects.toString(m.get("full_name"), null);
                Integer age = null;
                Object ageObj = m.get("age");
                if (ageObj != null && !ageObj.toString().isBlank()) {
                    age = Integer.parseInt(ageObj.toString());
                }
                ps.setInt(1, bookingId);
                ps.setString(2, name);
                if (age == null) ps.setNull(3, Types.INTEGER);
                else ps.setInt(3, age);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
	public int insertPayment(int bookingId, String paymentMode, String txnId, double amountPaid, String paymentStatus)
			throws Exception {
		String sql =
		        "INSERT INTO hbs.M_D_PAYMENTS "
		      + "(booking_id, payment_mode, transaction_id, amount_paid, payment_status) "
		      + "VALUES (?, ?, ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setInt(1, bookingId);
			ps.setString(2, paymentMode);
			ps.setString(3, txnId);
			ps.setDouble(4, amountPaid);
			ps.setString(5, paymentStatus);
			ps.executeUpdate();
			int paymentId = -1;
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next())
					paymentId = rs.getInt(1);
			}
			if (paymentId > 0) {
				try (PreparedStatement ps2 = conn.prepareStatement(
						"UPDATE hbs.M_D_BOOKINGS SET payment_id = ?, updated_at = GETDATE() WHERE booking_id = ?")) {
					ps2.setInt(1, paymentId);
					ps2.setInt(2, bookingId);
					ps2.executeUpdate();
				}
			}
			return paymentId;
		}
	}
	public int rescheduleBooking(int bookingId, Date newCheckIn, Date newCheckOut) throws Exception {
	    String q1 =
	        "SELECT room_id, status FROM hbs.M_D_BOOKINGS WHERE booking_id = ? AND is_deleted = 0";
	    Integer roomId = null;
	    String status = null;

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(q1)) {
	        ps.setInt(1, bookingId);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                roomId = rs.getInt("room_id");
	                status = rs.getString("status");
	            } else {
	                return 0;
	            }
	        }
	    }

	    if (status == null || "CANCELLED".equalsIgnoreCase(status) || "CHECKED_OUT".equalsIgnoreCase(status)) {
	        return 0;
	    }
	    String overlapCheck =
	        "SELECT 1 " +
	        "FROM hbs.M_D_BOOKINGS b " +
	        "WHERE b.room_id = ? AND b.is_deleted = 0 " +
	        "AND b.booking_id <> ? " +
	        "AND b.status IN ('BOOKED','PENDING') " +
	        "AND ( (? BETWEEN b.check_in_date AND b.check_out_date) " +
	        "OR (? BETWEEN b.check_in_date AND b.check_out_date) " +
	        "OR (b.check_in_date BETWEEN ? AND ?) " +
	        "OR (b.check_out_date BETWEEN ? AND ?) )";
	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(overlapCheck)) {
	        ps.setInt(1, roomId);
	        ps.setInt(2, bookingId);
	        ps.setDate(3, newCheckIn);
	        ps.setDate(4, newCheckOut);
	        ps.setDate(5, newCheckIn);
	        ps.setDate(6, newCheckOut);
	        ps.setDate(7, newCheckIn);
	        ps.setDate(8, newCheckOut);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                return -1;
	            }
	        }
	    }
	    String upd =
	        "UPDATE hbs.M_D_BOOKINGS " +
	        "SET check_in_date = ?, check_out_date = ?, updated_at = GETDATE() " +
	        "WHERE booking_id = ? AND is_deleted = 0";

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(upd)) {
	        ps.setDate(1, newCheckIn);
	        ps.setDate(2, newCheckOut);
	        ps.setInt(3, bookingId);
	        return ps.executeUpdate();
	    }
	}
	public void autoReleaseRoomsIfCheckoutPassed() throws Exception {
	    String sql = "UPDATE hbs.M_D_BOOKINGS " +
	                 "SET status='CHECKED_OUT', updated_at = GETDATE() " +
	                 "WHERE status='BOOKED' AND check_out_date < CAST(GETDATE() AS DATE)";
	    try(Connection con = DBConnection.getConnection();
	        PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.executeUpdate();
	    }
	}
	public Map<String,Object> cancelBookingAndRefund(int bookingId) throws Exception {
	    //String fetchSQL = "SELECT check_in_date, total_amount FROM hbs.M_D_BOOKINGS WHERE booking_id=? AND is_deleted=0";
	    String fetchSQL = "SELECT b.check_in_date, b.total_amount,count(m.member_id) as total_members FROM hbs.M_D_BOOKINGS b\r\n"
	    		+ "join hbs.M_D_MEMBERS m\r\n"
	    		+ "on m.booking_id=b.booking_id\r\n"
	    		+ "WHERE b.booking_id=? AND is_deleted=0\r\n"
	    		+ "group by b.check_in_date, b.total_amount\r\n";
	    String updateBookingSQL = "UPDATE hbs.M_D_BOOKINGS SET status='CANCELLED', updated_at=GETDATE() WHERE booking_id=?";
	    String insertRefundSQL = "INSERT INTO hbs.M_D_REFUNDS (booking_id, refund_amount) VALUES (?,?)";
	    String updatePayments="update p\r\n"
	    		+ "set p.is_refunded=1\r\n"
	    		+ "from hbs.M_D_PAYMENTS p\r\n"
	    		+ "join\r\n"
	    		+ "hbs.M_D_BOOKINGS b\r\n"
	    		+ "on\r\n"
	    		+ "p.booking_id=b.booking_id \r\n"
	    		+ "where b.payment_id is not null and p.booking_id=?";
	    String updateRefunds="update r\r\n"
	    		+ "set r.payment_id=p.payment_id\r\n"
	    		+ "from hbs.M_D_REFUNDS r\r\n"
	    		+ "join\r\n"
	    		+ "hbs.M_D_PAYMENTS p\r\n"
	    		+ "on\r\n"
	    		+ "r.booking_id=p.booking_id \r\n"
	    		+ "where p.is_refunded=1 and p.booking_id=?";
	    try(Connection con = DBConnection.getConnection()){
	        Date checkin = null;
	        double amount = 0;
	        int members=0;
	        try(PreparedStatement ps = con.prepareStatement(fetchSQL)){
	            ps.setInt(1, bookingId);
	            ResultSet rs = ps.executeQuery();
	            if(rs.next()){
	                checkin = rs.getDate("check_in_date");
	                amount = rs.getDouble("total_amount");
	                members=rs.getInt("total_members");
	            }else{
	                throw new Exception("Booking not found");
	            }
	        }
	        LocalDate today = LocalDate.now();
	        LocalDate ci = checkin.toLocalDate();
	        double discount=0;
	        long days = ChronoUnit.DAYS.between(today, ci);
	        double refundAmt = 0;
	        
	        if(days >= 7) discount=1;
	        else if(days >= 5) discount=0.25;
	        else if(days >= 3) discount=0.50;
	        else discount=0;
	        
	        amount/=members;
	        amount=amount-(amount*discount);
	        amount*=members;
	        DecimalFormat df = new DecimalFormat("#.00");
	        String f_amount=df.format(amount);
	        double _amount=Double.parseDouble(f_amount);
	        
	        refundAmt=_amount;
	        
	        try(PreparedStatement ps2 = con.prepareStatement(insertRefundSQL)){
	            ps2.setInt(1, bookingId);
	            ps2.setDouble(2, refundAmt);
	            ps2.executeUpdate();
	        }
		    try(PreparedStatement ps3 = con.prepareStatement(updateBookingSQL)){
	            ps3.setInt(1, bookingId);
	            ps3.executeUpdate();
	        }
		    try(PreparedStatement ps4 = con.prepareStatement(updatePayments)){
	            ps4.setInt(1, bookingId);
	            ps4.executeUpdate();
	        }
		    try(PreparedStatement ps5 = con.prepareStatement(updateRefunds)){
	            ps5.setInt(1, bookingId);
	            ps5.executeUpdate();
	        }
	        Map<String,Object> map = new HashMap<>();
	        map.put("refund_amount", refundAmt);
	        map.put("days_before", days);
	        return map;
	    }
	}
	
	public boolean updateBookingRating(int bookingId, double rating) throws Exception {
	    String sql = "UPDATE hbs.M_D_BOOKINGS SET ratings=? WHERE booking_id=?";
	    try(Connection con = DBConnection.getConnection();
	        PreparedStatement ps = con.prepareStatement(sql)){

	        ps.setDouble(1, rating);
	        ps.setInt(2, bookingId);

	        return ps.executeUpdate() > 0;
	    }
	}
	public boolean updateRating(int bookingId, double rating) throws Exception {
	    String sql = "UPDATE hbs.M_D_BOOKINGS SET ratings=? WHERE booking_id=?";

	    try(Connection con = DBConnection.getConnection();
	        PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.setDouble(1, rating);
	        ps.setInt(2, bookingId);
	        return ps.executeUpdate() > 0;
	    }
	}

	public void recalcHotelRating(int hotelId) throws Exception {
	    String sql = "UPDATE hbs.M_D_HOTELS SET ratings=(SELECT ROUND(AVG(ratings),1) FROM hbs.M_D_BOOKINGS WHERE hotel_id=? AND ratings IS NOT NULL) WHERE hotel_id=?";
	    try(Connection con = DBConnection.getConnection();
	        PreparedStatement ps = con.prepareStatement(sql)){
	        ps.setInt(1, hotelId);
	        ps.setInt(2, hotelId);
	        ps.executeUpdate();
	    }
	}
	
	public int getHotelIdByBookingId(int bookingId) throws Exception {
	    String sql = "SELECT hotel_id FROM hbs.M_D_BOOKINGS WHERE booking_id=?";
	    try(Connection con = DBConnection.getConnection();
	        PreparedStatement ps = con.prepareStatement(sql)){
	        ps.setInt(1, bookingId);
	        ResultSet rs = ps.executeQuery();
	        if(rs.next()) return rs.getInt(1);
	    }
	    return 0;
	}
	
	public Map<String, Object> getBookingSummary(int bookingId) throws Exception {
	    String sql = 
	            "SELECT b.booking_id,b.check_in_date,b.check_out_date,b.total_members,b.total_amount,b.status, " +
	            "h.hotel_name,h.location,h.image_data, " +
	            "r.room_number,r.room_type, " +
	            "p.payment_mode,p.transaction_id,p.payment_status " +
	            "FROM hbs.M_D_BOOKINGS b " +
	            "JOIN hbs.M_D_HOTELS h ON b.hotel_id=h.hotel_id " +
	            "JOIN hbs.M_D_ROOMS r ON b.room_id=r.room_id " +
	            "LEFT JOIN hbs.M_D_PAYMENTS p ON p.booking_id=b.booking_id AND p.is_deleted=0 " +
	            "WHERE b.booking_id=? AND b.is_deleted=0";

	    try(Connection con = DBConnection.getConnection();
	        PreparedStatement ps = con.prepareStatement(sql)){

	        ps.setInt(1, bookingId);
	        ResultSet rs = ps.executeQuery();

	        if(!rs.next()) return null;

	        Map<String,Object> map = new HashMap<>();
	        map.put("booking_id", rs.getInt("booking_id"));
	        map.put("check_in_date", rs.getDate("check_in_date"));
	        map.put("check_out_date", rs.getDate("check_out_date"));
	        map.put("total_members", rs.getInt("total_members"));
	        map.put("total_amount", rs.getDouble("total_amount"));
	        map.put("status", rs.getString("status"));
	        map.put("hotel_name", rs.getString("hotel_name"));
	        map.put("location", rs.getString("location"));
	        map.put("room_number", rs.getInt("room_number"));
	        map.put("room_type", rs.getString("room_type"));
	        map.put("payment_mode", rs.getString("payment_mode"));
	        map.put("transaction_id", rs.getString("transaction_id"));
	        map.put("payment_status", rs.getString("payment_status"));

	        byte[] imageBytes = rs.getBytes("image_data");
	        if(imageBytes != null){
	            String base64 = java.util.Base64.getEncoder().encodeToString(imageBytes);
	            map.put("hotel_image","data:image/jpeg;base64,"+base64);
	        }else{
	            map.put("hotel_image","/Frontend/images/no-image.png"); 
	        }

	        return map;
	    }
	}

}
