package dao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import config.DBConnection;
import modules.Room;
public class RoomDaoImpl implements RoomDao {
    private static final Logger logger = LogManager.getLogger(RoomDaoImpl.class);
    private static final String INSERT_SQL =
        "INSERT INTO hbs.M_D_ROOMS (hotel_id, room_number, floor_number, room_type, price_per_day, availability_status, created_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, GETDATE())";
    @Override
    public int saveRoom(Room room) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            String checkHotel = "SELECT hotel_id, no_of_floors, room_types FROM hbs.M_D_HOTELS WHERE hotel_id = ? AND is_deleted = 0";
            try (PreparedStatement ps = conn.prepareStatement(checkHotel)) {
                ps.setInt(1, room.getHotel_id());
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    logger.warn("Hotel not found for hotel_id=" + room.getHotel_id());
                    return -2;
                }
                int hotelFloors = rs.getInt("no_of_floors");
                String roomTypesCsv = rs.getString("room_types");
                if (room.getFloor_number() != null && hotelFloors > 0 && room.getFloor_number() > hotelFloors) {
                    logger.warn("Floor number " + room.getFloor_number() + " exceeds hotel's floor count " + hotelFloors);
                    return -4;
                }
                if (room.getRoom_type() != null && roomTypesCsv != null && !roomTypesCsv.isBlank()) {
                    boolean match = false;
                    String[] parts = roomTypesCsv.split(",");
                    for (String p : parts) {
                        if (p != null && p.trim().equalsIgnoreCase(room.getRoom_type().trim())) {
                            match = true;
                            break;
                        }
                    }
                    if (!match) {
                        logger.warn("Room type '" + room.getRoom_type() + "' not found in hotel's room_types (" + roomTypesCsv + ")");
                        return -3;
                    }
                } else {
                    if (room.getRoom_type() != null && (roomTypesCsv == null || roomTypesCsv.isBlank())) {
                        logger.warn("Hotel has no room_types configured but room_type provided.");
                        return -3;
                    }
                }
                if (room.getPrice_per_day() != null) {
                    if (room.getPrice_per_day().compareTo(new java.math.BigDecimal("0.00")) <= 0) {
                        logger.warn("Invalid price_per_day: " + room.getPrice_per_day());
                        return -5;
                    }
                }
                if (room.getRoom_number() != null && room.getFloor_number() != null) {
                    String dupSql = "SELECT COUNT(*) FROM hbs.M_D_ROOMS WHERE hotel_id = ? AND floor_number = ? AND room_number = ? AND is_deleted = 0";
                    try (PreparedStatement dupPs = conn.prepareStatement(dupSql)) {
                        dupPs.setInt(1, room.getHotel_id());
                        dupPs.setInt(2, room.getFloor_number());
                        dupPs.setInt(3, room.getRoom_number());
                        ResultSet dupRs = dupPs.executeQuery();
                        if (dupRs.next() && dupRs.getInt(1) > 0) {
                            logger.warn("Duplicate room_number found for hotel_id=" + room.getHotel_id() + ", floor=" + room.getFloor_number() + ", room_number=" + room.getRoom_number());
                            return -6;
                        }
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                if (room.getHotel_id() != null) ps.setInt(1, room.getHotel_id()); else ps.setNull(1, Types.INTEGER);
                if (room.getRoom_number() != null) ps.setInt(2, room.getRoom_number()); else ps.setNull(2, Types.INTEGER);
                if (room.getFloor_number() != null) ps.setInt(3, room.getFloor_number()); else ps.setNull(3, Types.INTEGER);
                ps.setString(4, room.getRoom_type());
                if (room.getPrice_per_day() != null) ps.setBigDecimal(5, room.getPrice_per_day()); else ps.setNull(5, Types.DECIMAL);
                ps.setString(6, room.getAvailability_status() != null ? room.getAvailability_status() : "NOT AVAILABLE");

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
    public boolean updateRoom(Room room) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            String checkHotel = "SELECT hotel_id, no_of_floors, room_types FROM hbs.M_D_HOTELS WHERE hotel_id = ? AND is_deleted = 0";
            try (PreparedStatement ps = conn.prepareStatement(checkHotel)) {
                ps.setInt(1, room.getHotel_id());
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    logger.warn("Hotel not found for hotel_id=" + room.getHotel_id());
                    return false;
                }
                int hotelFloors = rs.getInt("no_of_floors");
                String roomTypesCsv = rs.getString("room_types");

                if (room.getFloor_number() != null && hotelFloors > 0 && room.getFloor_number() > hotelFloors) {
                    throw new Exception("Floor number exceeds hotel's capacity (" + hotelFloors + ")");
                }
                if (room.getRoom_type() != null && roomTypesCsv != null && !roomTypesCsv.isBlank()) {
                    boolean match = false;
                    String[] parts = roomTypesCsv.split(",");
                    for (String p : parts) {
                        if (p != null && p.trim().equalsIgnoreCase(room.getRoom_type().trim())) {
                            match = true;
                            break;
                        }
                    }
                    if (!match) throw new Exception("Room type '" + room.getRoom_type() + "' is not valid for this hotel.");
                } else {
                    if (room.getRoom_type() != null && (roomTypesCsv == null || roomTypesCsv.isBlank())) {
                        throw new Exception("Hotel has no room_types configured; cannot accept room_type.");
                    }
                }
                if (room.getPrice_per_day() != null && room.getPrice_per_day().compareTo(new java.math.BigDecimal("0.00")) <= 0) {
                    throw new Exception("price_per_day must be greater than 0.");
                }
                if (room.getRoom_number() != null && room.getFloor_number() != null) {
                    String dupSql = "SELECT COUNT(*) FROM hbs.M_D_ROOMS WHERE hotel_id = ? AND floor_number = ? AND room_number = ? AND is_deleted = 0 AND room_id <> ?";
                    try (PreparedStatement dupPs = conn.prepareStatement(dupSql)) {
                        dupPs.setInt(1, room.getHotel_id());
                        dupPs.setInt(2, room.getFloor_number());
                        dupPs.setInt(3, room.getRoom_number());
                        dupPs.setInt(4, room.getRoom_id() != null ? room.getRoom_id() : -1);
                        ResultSet dupRs = dupPs.executeQuery();
                        if (dupRs.next() && dupRs.getInt(1) > 0) {
                            throw new Exception("Another active room with same room_number exists on this hotel/floor.");
                        }
                    }
                }
            }

            String sql = "UPDATE hbs.M_D_ROOMS SET hotel_id=?, room_number=?, floor_number=?, room_type=?, price_per_day=?, availability_status=?, updated_at=GETDATE() WHERE room_id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (room.getHotel_id() != null) ps.setInt(1, room.getHotel_id()); else ps.setNull(1, Types.INTEGER);
                if (room.getRoom_number() != null) ps.setInt(2, room.getRoom_number()); else ps.setNull(2, Types.INTEGER);
                if (room.getFloor_number() != null) ps.setInt(3, room.getFloor_number()); else ps.setNull(3, Types.INTEGER);
                ps.setString(4, room.getRoom_type());
                if (room.getPrice_per_day() != null) ps.setBigDecimal(5, room.getPrice_per_day()); else ps.setNull(5, Types.DECIMAL);
                ps.setString(6, room.getAvailability_status());
                ps.setInt(7, room.getRoom_id());

                int rows = ps.executeUpdate();
                return rows > 0;
            }
        }
    }

    
    @Override
    public List<Room> getRoomsByHotelId(int hotelId, int offset, int limit) throws Exception {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM hbs.M_D_ROOMS WHERE hotel_id = ? ORDER BY room_id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            ps.setInt(2, offset);
            ps.setInt(3, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
        }
        return rooms;
    }
    
    @Override
    public List<Room> getRoomsByHotelId(int hotelId) throws Exception {
        List<Room> rooms = new ArrayList<>();

        String sql = "SELECT * FROM hbs.M_D_ROOMS WHERE hotel_id = ? AND is_deleted = 0 ORDER BY room_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, hotelId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }

        } catch (Exception e) {
            logger.error("DAO: Error fetching rooms by hotel ID = " + hotelId, e);
            throw e;
        }

        logger.info("DAO: fetched rooms by hotel ID=" + hotelId + ", count=" + rooms.size());
        return rooms;
    }
    @Override
    public int getRoomCountByHotelId(int hotelId) throws Exception {
        String sql = "SELECT COUNT(*) FROM hbs.M_D_ROOMS WHERE hotel_id = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
    private Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        Room r = new Room();
        r.setRoom_id(rs.getInt("room_id"));
        r.setHotel_id(rs.getInt("hotel_id"));
        r.setCapacity(rs.getInt("capacity"));
		/* r.setHotel_name(rs.getString("hotel_name")); */
        int rn = rs.getInt("room_number");
        if (!rs.wasNull()) r.setRoom_number(rn);
        int fn = rs.getInt("floor_number");
        if (!rs.wasNull()) r.setFloor_number(fn);
        r.setRoom_type(rs.getString("room_type"));
        r.setPrice_per_day(rs.getBigDecimal("price_per_day"));
        r.setAvailability_status(rs.getString("availability_status"));
        r.setIs_deleted(rs.getBoolean("is_deleted"));
        r.setCreated_at(rs.getTimestamp("created_at"));
        r.setUpdated_at(rs.getTimestamp("updated_at"));
        
        return r;
    }
    @Override
    public boolean restoreRoom(int id) throws Exception {
        String sql = "UPDATE hbs.M_D_ROOMS SET is_deleted = 0, updated_at = GETDATE() WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }
    @Override
    public List<Room> getAllRooms() throws Exception {
        List<Room> rooms = new ArrayList<>();
        String sql = "select r.room_id,r.hotel_id,h.hotel_name,r.room_number,r.floor_number,r.room_type,r.price_per_day,\r\n"
        		+ "r.availability_status,r.is_deleted,r.created_at,r.updated_at,r.capacity\r\n"
        		+ "from hbs.M_D_ROOMS r\r\n"
        		+ "join hbs.M_D_HOTELS h\r\n"
        		+ "on h.hotel_id=r.hotel_id\r\n"
        		+ "ORDER BY r.room_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
				/*
				 * Room r = mapResultSetToRoom(rs); rooms.add(r);
				 */
            	
            	Room r = new Room();
                r.setRoom_id(rs.getInt("room_id"));
                r.setHotel_id(rs.getInt("hotel_id"));
                r.setCapacity(rs.getInt("capacity"));
                r.setHotel_name(rs.getString("hotel_name"));
                int rn = rs.getInt("room_number");
                if (!rs.wasNull()) r.setRoom_number(rn);
                int fn = rs.getInt("floor_number");
                if (!rs.wasNull()) r.setFloor_number(fn);
                r.setRoom_type(rs.getString("room_type"));
                r.setPrice_per_day(rs.getBigDecimal("price_per_day"));
                r.setAvailability_status(rs.getString("availability_status"));
                r.setIs_deleted(rs.getBoolean("is_deleted"));
                r.setCreated_at(rs.getTimestamp("created_at"));
                r.setUpdated_at(rs.getTimestamp("updated_at"));
                
                rooms.add(r);
            }
        }
        logger.info("DAO: fetched rooms count=" + rooms.size());
        return rooms;
    }
    @Override
    public Room getRoomById(int roomId) throws Exception {
        String sql = "SELECT * FROM hbs.M_D_ROOMS WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToRoom(rs);
            }
        }
        return null;
    }
    @Override
    public boolean deleteRoom(int id) throws Exception {
        String sql = "UPDATE hbs.M_D_ROOMS SET is_deleted = 1, updated_at = GETDATE() WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }

}
