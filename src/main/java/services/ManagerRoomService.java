package services;

import config.DBConnection;
import dao.ManagerRoomDaoImpl;
import modules.ManagerRoom;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class ManagerRoomService {
    private static final Logger logger = LogManager.getLogger(ManagerRoomService.class);
    private final ManagerRoomDaoImpl dao = new ManagerRoomDaoImpl();

    private Integer getHotelIdForManager(int managerId) throws Exception {
        String sql = "SELECT hotel_id FROM hbs.M_D_USERS WHERE user_id=? AND UPPER(role)='MANAGER' AND is_deleted=0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Integer h = (Integer) rs.getObject("hotel_id");
                    return (h != null && h != 0) ? h : null;
                }
            }
        }
        return null;
    }

    public int addRoomForManager(int managerId, ManagerRoom r) throws Exception {
        Integer hotelId = getHotelIdForManager(managerId);
        if (hotelId == null) throw new Exception("No hotel assigned to this manager.");
        return dao.addRoomForHotel(hotelId, r);
    }

    public List<ManagerRoom> getMyRooms(int managerId) throws Exception {
        Integer hotelId = getHotelIdForManager(managerId);
        if (hotelId == null) throw new Exception("No hotel assigned to this manager.");
        return dao.getRoomsByHotel(hotelId);
    }
    public boolean updateMyRoom(int managerId, ManagerRoom r) throws Exception {
        Integer hotelId = getHotelIdForManager(managerId);
        if (hotelId == null) throw new Exception("No hotel assigned.");
        return dao.updateRoomForHotel(hotelId, r);
    }

    public boolean deleteMyRoom(int managerId, int roomId) throws Exception {
        Integer hotelId = getHotelIdForManager(managerId);
        if (hotelId == null) throw new Exception("No hotel assigned.");
        return dao.deleteRoomForHotel(hotelId, roomId);
    }
    public Integer getHotelIdForManagerPublic(int managerId) throws Exception {
        return getHotelIdForManager(managerId);
    }
    public boolean checkDuplicateRoom(int managerId, int roomNumber) throws Exception {
        Integer hotelId = getHotelIdForManager(managerId);
        if(hotelId == null) throw new Exception("No hotel assigned to this manager.");
        return dao.existsRoomNumber(hotelId, roomNumber);
    }



}

