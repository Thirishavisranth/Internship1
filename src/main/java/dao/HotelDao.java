package dao;
import java.sql.SQLException;
import java.util.List;
import modules.Hotel;
public interface HotelDao {
   
    int saveHotel(Hotel hotel) throws SQLException, Exception;
    List<Hotel> getAllHotels() throws Exception;
    Hotel getHotelById(int hotelId) throws Exception;
    boolean deleteHotel(int id) throws Exception;
    boolean restoreHotel(int id) throws Exception;
    boolean updateHotel(Hotel hotel) throws Exception;
    int getHotelCountByLocation(String location,Double minRating) throws Exception;
    List<Hotel> getActiveHotels() throws Exception;
	List<Hotel> getHotelsByLocation(String location, Double minRating, int offset, int limit) throws Exception;

    
}
