package dao;
import java.sql.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import config.DBConnection;
import modules.Hotel;
public class HotelDaoImpl implements HotelDao {
	private static final Logger logger = LogManager.getLogger(HotelDaoImpl.class);
    private static final String INSERT_SQL =
        "INSERT INTO hbs.M_D_HOTELS (hotel_name, no_of_floors, room_types, ratings, location, email, phone_num, image_id, image_data, image_hash, created_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE())";
    @Override
    public int saveHotel(Hotel hotel) throws Exception {
        logger.debug("DAO: Checking duplicates for hotel_name={} and image_hash={}");
        try (Connection conn = DBConnection.getConnection()) {
            String checkName = "SELECT COUNT(*) FROM hbs.M_D_HOTELS WHERE LOWER(hotel_name) = LOWER(?) AND is_deleted = 0";
            try (PreparedStatement ps = conn.prepareStatement(checkName)) {
                ps.setString(1, hotel.getHotel_name());
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    logger.warn("Duplicate hotel name found: {}");
                    return -2; 
                }
            }
            if (hotel.getImage_hash() != null) {
                String checkImage = "SELECT COUNT(*) FROM hbs.M_D_HOTELS WHERE image_hash = ? AND is_deleted = 0";
                try (PreparedStatement ps = conn.prepareStatement(checkImage)) {
                    ps.setString(1, hotel.getImage_hash());
                    ResultSet rs = ps.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        logger.warn("Duplicate image detected: {}");
                        return -3;
                    }
                }
            }
            String insertSql =
                "INSERT INTO hbs.M_D_HOTELS (hotel_name, no_of_floors, room_types, ratings, location, email, phone_num, image_id, image_data, image_hash, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE())";

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, hotel.getHotel_name());
                if (hotel.getNo_of_floors() != null)
                    ps.setInt(2, hotel.getNo_of_floors());
                else
                    ps.setNull(2, Types.INTEGER);
                ps.setString(3, hotel.getRoom_types());
                ps.setNull(4, Types.DECIMAL);
                ps.setString(5, hotel.getLocation());
                ps.setString(6, hotel.getEmail());
                ps.setString(7, hotel.getPhone_num()); 
                ps.setString(8, hotel.getImage_id() != null ? hotel.getImage_id().toString() : null);
                ps.setBytes(9, hotel.getImage_data());
                ps.setString(10, hotel.getImage_hash());

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) return rs.getInt(1);
                }
                return -1;
            }
        }
        
    }
    
    @Override
    public List<Hotel> getAllHotels() throws Exception {
        List<Hotel> hotels = new ArrayList<>();
        
        String sql = "SELECT h.hotel_id,h.hotel_name,h.no_of_floors,h.room_types,count(r.room_id) as no_of_rooms,h.ratings,h.phone_num,\r\n"
        		+ "h.location,h.email,h.image_id,h.image_data,h.image_hash,h.is_deleted,h.created_at,h.updated_at FROM hbs.M_D_HOTELS h \r\n"
        		+ "left join hbs.M_D_ROOMS r on\r\n"
        		+ "h.hotel_id=r.hotel_id\r\n"
        		+ "group by h.hotel_id,h.hotel_name,h.no_of_floors,h.room_types,h.ratings,h.phone_num,\r\n"
        		+ "h.location,h.email,h.image_id,h.image_data,h.image_hash,h.is_deleted,h.created_at,h.updated_at\r\n"
        		+ "ORDER BY h.ratings DESC, h.hotel_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Hotel h = new Hotel();
                h.setHotel_id(rs.getInt("hotel_id"));
                h.setHotel_name(rs.getString("hotel_name"));
                h.setNo_of_floors(rs.getInt("no_of_floors"));
                h.setRoom_types(rs.getString("room_types"));
                h.setNo_of_rooms(rs.getInt("no_of_rooms"));
                h.setRatings(rs.getDouble("ratings"));
                h.setLocation(rs.getString("location"));
                h.setEmail(rs.getString("email"));
                h.setPhone_num(rs.getString("phone_num"));
                h.setImage_id(rs.getObject("image_id", java.util.UUID.class));
                h.setImage_hash(rs.getString("image_hash"));
                h.setImage_data(rs.getBytes("image_data"));
                if (h.getImage_data() != null) {
                    String base64 = Base64.getEncoder().encodeToString(h.getImage_data());
                    h.setImage_hash("data:image/jpeg;base64," + base64);
                }
                h.setIs_deleted(rs.getBoolean("is_deleted"));
                h.setCreated_at(rs.getTimestamp("created_at"));
                h.setUpdated_at(rs.getTimestamp("updated_at"));

                hotels.add(h);
            }
        }
        logger.info("DAO: Fetched " + hotels.size() + " hotels.");
        return hotels;
    }
        @Override
    public Hotel getHotelById(int hotelId) throws Exception {
        String sql = "SELECT * FROM hbs.M_D_HOTELS WHERE hotel_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Hotel h = new Hotel();
                h.setHotel_id(rs.getInt("hotel_id"));
                h.setHotel_name(rs.getString("hotel_name"));
                h.setNo_of_floors(rs.getInt("no_of_floors"));
                h.setRoom_types(rs.getString("room_types"));
                h.setRatings(rs.getDouble("ratings"));
                h.setLocation(rs.getString("location"));
                h.setEmail(rs.getString("email"));
                h.setPhone_num(rs.getString("phone_num"));
                h.setImage_id(rs.getObject("image_id", java.util.UUID.class));
                h.setImage_hash(rs.getString("image_hash"));
                h.setImage_data(rs.getBytes("image_data"));
                if (h.getImage_data() != null) {
                    String base64 = Base64.getEncoder().encodeToString(h.getImage_data());
                    h.setImage_hash("data:image/jpeg;base64," + base64);
                }
                h.setIs_deleted(rs.getBoolean("is_deleted"));
                h.setCreated_at(rs.getTimestamp("created_at"));
                h.setUpdated_at(rs.getTimestamp("updated_at"));

                return h;
            }
        }
        return null;
    }
    
    @Override
    public boolean updateHotel(Hotel hotel) throws Exception {
        String sql = "UPDATE hbs.M_D_HOTELS SET hotel_name=?, no_of_floors=?, room_types=?, ratings=?, location=?, email=?, phone_num=?, image_id=?, image_data=?, image_hash=?, updated_at=GETDATE() WHERE hotel_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hotel.getHotel_name());
            ps.setObject(2, hotel.getNo_of_floors(), Types.INTEGER);
            ps.setString(3, hotel.getRoom_types());
            ps.setObject(4, hotel.getRatings(), Types.DOUBLE);
            ps.setString(5, hotel.getLocation());
            ps.setString(6, hotel.getEmail());
            ps.setString(7, hotel.getPhone_num());
            ps.setObject(8, hotel.getImage_id() != null ? hotel.getImage_id().toString() : null);
            ps.setBytes(9, hotel.getImage_data());
            ps.setString(10, hotel.getImage_hash());
            ps.setInt(11, hotel.getHotel_id());
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }
    
    @Override
    public List<Hotel> getHotelsByLocation(String location, Double minRating, int offset, int limit) throws Exception {
        List<Hotel> hotels = new ArrayList<>();

        String sql = 
                "SELECT * " +
                "FROM hbs.M_D_HOTELS " +
                "WHERE LOWER(location) LIKE LOWER(?) " +
                "AND (? IS NULL OR ratings >= ?) " +
                "ORDER BY ratings DESC, hotel_id DESC " +
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + location + "%");
            if (minRating != null) {
                ps.setDouble(2, minRating);
                ps.setDouble(3, minRating);
            } else {
                ps.setNull(2, Types.DOUBLE);
                ps.setNull(3, Types.DOUBLE);
            }
            ps.setInt(4, offset);
            ps.setInt(5, limit);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Hotel h = new Hotel();
                h.setHotel_id(rs.getInt("hotel_id"));
                h.setHotel_name(rs.getString("hotel_name"));
                h.setNo_of_floors(rs.getInt("no_of_floors"));
                h.setRoom_types(rs.getString("room_types"));
                h.setRatings(rs.getDouble("ratings"));
                h.setLocation(rs.getString("location"));
                h.setEmail(rs.getString("email"));
                h.setPhone_num(rs.getString("phone_num"));
                h.setImage_id(rs.getObject("image_id", java.util.UUID.class));
                h.setImage_hash(rs.getString("image_hash"));
                h.setImage_data(rs.getBytes("image_data"));
                if (h.getImage_data() != null) {
                    String base64 = Base64.getEncoder().encodeToString(h.getImage_data());
                    h.setImage_hash("data:image/jpeg;base64," + base64);
                }
                h.setIs_deleted(rs.getBoolean("is_deleted"));
                h.setCreated_at(rs.getTimestamp("created_at"));
                h.setUpdated_at(rs.getTimestamp("updated_at"));
                hotels.add(h);
            }
        }
        return hotels;
    }
    
    public int getHotelCountByLocation(String location, Double minRating) throws Exception {
    	String sql = 
    	        "SELECT COUNT(*) FROM hbs.M_D_HOTELS " +
    	        "WHERE LOWER(location) LIKE LOWER(?) " +
    	        "AND (? IS NULL OR ratings >= ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + location + "%");
            if (minRating != null) {
                ps.setDouble(2, minRating);
                ps.setDouble(3, minRating);
            } else {
                ps.setNull(2, Types.DOUBLE);
                ps.setNull(3, Types.DOUBLE);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    @Override
    public boolean deleteHotel(int hotelId) throws Exception {
        String sqlPayments = 
            "UPDATE hbs.M_D_PAYMENTS " +
            "SET is_deleted = 1, updated_at = GETDATE() " +
            "WHERE booking_id IN (SELECT b.booking_id FROM hbs.M_D_BOOKINGS b WHERE b.hotel_id = ? AND b.is_deleted = 0)";

        String sqlBookings = 
            "UPDATE hbs.M_D_BOOKINGS " +
            "SET is_deleted = 1, updated_at = GETDATE() " +
            "WHERE hotel_id = ? AND is_deleted = 0";

        String sqlRooms = 
            "UPDATE hbs.M_D_ROOMS " +
            "SET is_deleted = 1, updated_at = GETDATE() " +
            "WHERE hotel_id = ? AND is_deleted = 0";

        String sqlHotel = 
            "UPDATE hbs.M_D_HOTELS " +
            "SET is_deleted = 1, updated_at = GETDATE() " +
            "WHERE hotel_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (
                PreparedStatement psPay = conn.prepareStatement(sqlPayments);
                PreparedStatement psBook = conn.prepareStatement(sqlBookings);
                PreparedStatement psRoom = conn.prepareStatement(sqlRooms);
                PreparedStatement psHotel = conn.prepareStatement(sqlHotel)
            ) {
                
                psPay.setInt(1, hotelId);
                psPay.executeUpdate();

                
                psBook.setInt(1, hotelId);
                psBook.executeUpdate();

                psRoom.setInt(1, hotelId);
                psRoom.executeUpdate();

                psHotel.setInt(1, hotelId);
                int hotelRows = psHotel.executeUpdate();

                conn.commit();
                conn.setAutoCommit(oldAuto);
                return hotelRows > 0;
            } catch (Exception ex) {
                conn.rollback();
                conn.setAutoCommit(true);
                throw ex;
            }
        }
    }

    @Override
    public boolean restoreHotel(int hotelId) throws Exception {
        String sqlHotel = 
            "UPDATE hbs.M_D_HOTELS " +
            "SET is_deleted = 0, updated_at = GETDATE() " +
            "WHERE hotel_id = ? AND is_deleted = 1";

        String sqlRooms = 
            "UPDATE hbs.M_D_ROOMS " +
            "SET is_deleted = 0, updated_at = GETDATE() " +
            "WHERE hotel_id = ? AND is_deleted = 1";

        String sqlBookings = 
            "UPDATE hbs.M_D_BOOKINGS " +
            "SET is_deleted = 0, updated_at = GETDATE() " +
            "WHERE hotel_id = ? AND is_deleted = 1";

        String sqlPayments = 
            "UPDATE hbs.M_D_PAYMENTS " +
            "SET is_deleted = 0, updated_at = GETDATE() " +
            "WHERE booking_id IN (SELECT b.booking_id FROM hbs.M_D_BOOKINGS b WHERE b.hotel_id = ? AND b.is_deleted = 0) " +
            "AND is_deleted = 1";

        try (Connection conn = DBConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (
                PreparedStatement psHotel = conn.prepareStatement(sqlHotel);
                PreparedStatement psRoom  = conn.prepareStatement(sqlRooms);
                PreparedStatement psBook  = conn.prepareStatement(sqlBookings);
                PreparedStatement psPay   = conn.prepareStatement(sqlPayments)
            ) {
               
                psHotel.setInt(1, hotelId);
                int hotelRows = psHotel.executeUpdate();

                psRoom.setInt(1, hotelId);
                psRoom.executeUpdate();

                psBook.setInt(1, hotelId);
                psBook.executeUpdate();

                psPay.setInt(1, hotelId);
                psPay.executeUpdate();

                conn.commit();
                conn.setAutoCommit(oldAuto);
                return hotelRows > 0;
            } catch (Exception ex) {
                conn.rollback();
                conn.setAutoCommit(true);
                throw ex;
            }
        }
    }
    @Override
    public List<Hotel> getActiveHotels() throws Exception {
        List<Hotel> hotels = new ArrayList<>();

        String sql = "SELECT * FROM hbs.M_D_HOTELS WHERE is_deleted = 0 ORDER BY ratings DESC, hotel_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Hotel h = new Hotel();
                h.setHotel_id(rs.getInt("hotel_id"));
                h.setHotel_name(rs.getString("hotel_name"));
                h.setNo_of_floors(rs.getInt("no_of_floors"));
                h.setRoom_types(rs.getString("room_types"));
                h.setRatings(rs.getDouble("ratings"));
                h.setLocation(rs.getString("location"));
                h.setEmail(rs.getString("email"));
                h.setPhone_num(rs.getString("phone_num"));
                h.setImage_id(rs.getObject("image_id", java.util.UUID.class));
                h.setImage_hash(rs.getString("image_hash"));
                h.setImage_data(rs.getBytes("image_data"));
                h.setIs_deleted(rs.getBoolean("is_deleted"));
                h.setCreated_at(rs.getTimestamp("created_at"));
                h.setUpdated_at(rs.getTimestamp("updated_at"));

                hotels.add(h);
            }
        }
        return hotels;
    }


}