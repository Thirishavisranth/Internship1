package services;

import java.util.List;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import dao.RoomDaoImpl;
import modules.Room;

public class RoomService {
    private static final Logger logger = LogManager.getLogger(RoomService.class);
    private final RoomDaoImpl roomDao = new RoomDaoImpl();

    public int addRoom(Room room) throws Exception {
        logger.info("Service: adding room for hotel_id=" + room.getHotel_id());
        int res = roomDao.saveRoom(room);
        switch (res) {
            case -2:
                throw new Exception("Hotel not found. Please provide a valid hotel_id.");
            case -3:
                throw new Exception("Room type is not valid for the specified hotel.");
            case -4:
                throw new Exception("Floor number exceeds hotel's number of floors.");
            case -5:
                throw new Exception("price_per_day must be greater than 0.");
            case -1:
                throw new Exception("Error inserting room record.");
            default:
                logger.info("Service: room inserted with id " + res);
                return res;
        }
    }

    public List<Room> getAllRooms() throws Exception {
        return roomDao.getAllRooms();
    }

    public Room getRoomById(int id) throws Exception {
        return roomDao.getRoomById(id);
    }

    public boolean deleteRoom(int id) throws Exception {
        return roomDao.deleteRoom(id);
    }

    public boolean restoreRoom(int id) throws Exception {
        return roomDao.restoreRoom(id);
    }

    public boolean updateRoom(Room room) throws Exception {
        logger.info("Service: updating room id=" + room.getRoom_id());
        return roomDao.updateRoom(room);
    }

    public List<Room> getRoomsByHotelId(int hotelId, int page, int pageSize) throws Exception {
        int offset = (page - 1) * pageSize;
        return roomDao.getRoomsByHotelId(hotelId, offset, pageSize);
    }
    
    public List<Room> getRoomsByHotelId(int hotelId) throws Exception {
        logger.info("Service: Fetching all rooms for hotel ID=" + hotelId);
        return roomDao.getRoomsByHotelId(hotelId);
    }


    public int getRoomCountByHotelId(int hotelId) throws Exception {
        return roomDao.getRoomCountByHotelId(hotelId);
    }
    
}
