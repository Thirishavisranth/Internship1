package dao;

import java.sql.SQLException;
import java.util.List;

import modules.Room;

public interface RoomDao {
    
    int saveRoom(Room room) throws SQLException, Exception;

    List<Room> getAllRooms() throws Exception;
    Room getRoomById(int roomId) throws Exception;
    boolean deleteRoom(int id) throws Exception;
    boolean restoreRoom(int id) throws Exception;
    boolean updateRoom(Room room) throws Exception;
    List<Room> getRoomsByHotelId(int hotelId, int offset, int limit) throws Exception;
    int getRoomCountByHotelId(int hotelId) throws Exception;
    List<Room> getRoomsByHotelId(int hotelId) throws Exception;

}
