package dao;

import config.DBConnection;
import modules.ManagerRoom;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ManagerRoomDaoImpl implements ManagerRoomDao {
    private static final Logger logger = LogManager.getLogger(ManagerRoomDaoImpl.class);

    @Override
    public int addRoomForHotel(int hotelId, ManagerRoom r) throws Exception {
        String sql = "INSERT INTO hbs.M_D_ROOMS " +
                "(hotel_id, room_number, floor_number, room_type, price_per_day, availability_status, is_deleted, created_at, capacity) " +
                "VALUES (?, ?, ?, ?, ?, 'AVAILABLE', 0, GETDATE(), ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, hotelId);
            ps.setInt(2, r.getRoom_number());
            ps.setInt(3, r.getFloor_number());
            ps.setString(4, r.getRoom_type());
            ps.setBigDecimal(5, r.getPrice_per_day());
            if (r.getCapacity() != null) ps.setInt(6, r.getCapacity()); else ps.setNull(6, Types.INTEGER);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
            return -1;
        }
    }

    @Override
    public List<ManagerRoom> getRoomsByHotel(int hotelId) throws Exception {
        String sql = "SELECT room_id, hotel_id, room_number, floor_number, room_type, price_per_day, capacity " +
                     "FROM hbs.M_D_ROOMS WHERE is_deleted=0 AND hotel_id=? ORDER BY room_number";
        List<ManagerRoom> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ManagerRoom r = new ManagerRoom();
                    r.setRoom_id(rs.getInt("room_id"));
                    r.setHotel_id(rs.getInt("hotel_id"));
                    r.setRoom_number(rs.getInt("room_number"));
                    r.setFloor_number(rs.getInt("floor_number"));
                    r.setRoom_type(rs.getString("room_type"));
                    r.setPrice_per_day(rs.getBigDecimal("price_per_day"));
                    r.setCapacity((Integer) rs.getObject("capacity"));
                    list.add(r);
                }
            }
        }
        return list;
    }
    
    
    @Override
    public boolean updateRoomForHotel(int hotelId, ManagerRoom r) throws Exception {
        String sql = "UPDATE hbs.M_D_ROOMS SET room_number=?, floor_number=?, room_type=?, price_per_day=?, " +
                     "availability_status=?, capacity=?, updated_at=GETDATE() " +
                     "WHERE room_id=? AND hotel_id=? AND is_deleted=0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getRoom_number());
            ps.setInt(2, r.getFloor_number());
            ps.setString(3, r.getRoom_type());
            ps.setBigDecimal(4, r.getPrice_per_day());
            ps.setString(5, r.getAvailability_status());
            if (r.getCapacity() != null) ps.setInt(6, r.getCapacity()); else ps.setNull(6, Types.INTEGER);
            ps.setInt(7, r.getRoom_id());
            ps.setInt(8, hotelId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteRoomForHotel(int hotelId, int roomId) throws Exception {
        String sql = "UPDATE hbs.M_D_ROOMS SET is_deleted=1, updated_at=GETDATE() WHERE room_id=? AND hotel_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, hotelId);
            return ps.executeUpdate() > 0;
        }
    }
    public boolean existsRoomNumber(int hotelId, int roomNumber) throws Exception {
        String sql = "SELECT COUNT(*) FROM hbs.M_D_ROOMS WHERE hotel_id=? AND room_number=? AND is_deleted=0";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, hotelId);
            ps.setInt(2, roomNumber);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }


}