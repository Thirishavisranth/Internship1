package dao;
import java.sql.*;
import java.sql.Date;
import java.util.*;
import java.util.Base64;
import org.apache.log4j.Logger;
import config.DBConnection;
import modules.AvailableRoomResult;
public class BookingSearchDao {
    private static final Logger logger = Logger.getLogger(BookingSearchDao.class);
    public List<AvailableRoomResult> searchAvailableRooms(String location, Date checkIn, Date checkOut, int members) throws Exception {
        List<AvailableRoomResult> results = new ArrayList<>();
        String sql =
                "SELECT " + "h.hotel_id, " + "h.hotel_name, " + "h.location, " + "r.room_type, " + "COUNT(r.room_id) AS available_count, " + "h.image_data " +
                "FROM " + "hbs.M_D_HOTELS h " +
                "JOIN " +
                "    hbs.M_D_ROOMS r ON h.hotel_id = r.hotel_id " +
                "WHERE " +
                "    h.is_deleted = 0 " +
                "    AND r.is_deleted = 0 " +
                "    AND LOWER(h.location) LIKE LOWER(?) " +
                "    AND r.availability_status = 'AVAILABLE' " +
                "    AND r.capacity >= ? " + 
                "    AND NOT EXISTS ( " +
                "        SELECT 1 FROM hbs.M_D_BOOKINGS b " +
                "        WHERE b.room_id = r.room_id " +
                "          AND b.is_deleted = 0 " +
                "          AND b.status IN ('BOOKED', 'PENDING') " +
                "          AND ( " +
                "                (? BETWEEN b.check_in_date AND b.check_out_date) " +
                "             OR (? BETWEEN b.check_in_date AND b.check_out_date) " +
                "             OR (b.check_in_date BETWEEN ? AND ?) " +
                "             OR (b.check_out_date BETWEEN ? AND ?) " +
                "          ) " +
                "    ) " +
                "GROUP BY " +
                "    h.hotel_id, h.hotel_name, h.location, r.room_type, h.image_data " +
                "ORDER BY " +
                "    h.hotel_id, r.room_type";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + location + "%");
            ps.setInt(2, members); 
            ps.setDate(3, checkIn);
            ps.setDate(4, checkOut);
            ps.setDate(5, checkIn);
            ps.setDate(6, checkOut);
            ps.setDate(7, checkIn);
            ps.setDate(8, checkOut);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                AvailableRoomResult res = new AvailableRoomResult();
                res.setHotel_id(rs.getInt("hotel_id"));
                res.setHotel_name(rs.getString("hotel_name"));
                res.setLocation(rs.getString("location"));
                res.setRoom_type(rs.getString("room_type"));
                res.setAvailable_count(rs.getInt("available_count"));

                byte[] imageData = rs.getBytes("image_data");
                if (imageData != null && imageData.length > 0) {
                    String base64 = Base64.getEncoder().encodeToString(imageData);
                    res.setImage_src("data:image/jpeg;base64," + base64);
                } else {
                    res.setImage_src(null);
                }

                results.add(res);
            }
        }
        return results;
    }

}
