package dao;

import java.util.List;
import modules.ManagerRoom;

public interface ManagerRoomDao {
    int addRoomForHotel(int hotelId, ManagerRoom r) throws Exception;
    List<ManagerRoom> getRoomsByHotel(int hotelId) throws Exception;
    boolean updateRoomForHotel(int hotelId, ManagerRoom r) throws Exception;   
    boolean deleteRoomForHotel(int hotelId, int roomId) throws Exception;      
    public boolean existsRoomNumber(int hotelId, int roomNumber) throws Exception;
}
