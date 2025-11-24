package services;
import java.util.List;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import dao.HotelDaoImpl;
import modules.Hotel;
public class HotelService {
    private static final Logger logger = LogManager.getLogger(HotelService.class);
    private final HotelDaoImpl hotelDao = new HotelDaoImpl();
    public int addHotel(Hotel hotel) throws Exception {
        logger.debug("Service: saving hotel {}");
        int result = hotelDao.saveHotel(hotel);

        if (result == -2) {
            logger.warn("Service: Duplicate hotel name {}");
            throw new Exception("Duplicate hotel name. Please choose another name.");
        } else if (result == -3) {
            logger.warn("Service: Duplicate image detected for {}");
            throw new Exception("Duplicate image detected. Please upload another image.");
        } else if (result == -1) {
            throw new Exception("Error inserting hotel record.");
        }

        logger.info("Service: hotel saved with id {}");
        return result;
    }
    public List<Hotel> getAllHotels() throws Exception {
        logger.info("Service: Fetching all hotels...");
        return hotelDao.getAllHotels();
    }
    public Hotel getHotelById(int id) throws Exception {
        logger.info("Service: Fetching hotel by ID = " + id);
        return hotelDao.getHotelById(id);
    }
    public boolean deleteHotel(int id) throws Exception {
        logger.info("Service: Deleting hotel id=" + id);
        return hotelDao.deleteHotel(id);
    }
    public boolean restoreHotel(int id) throws Exception {
        logger.info("Service: Restoring deleted hotel id=" + id);
        return hotelDao.restoreHotel(id);
    }
    public boolean updateHotel(Hotel hotel) throws Exception {
        logger.info("Service: Updating hotel id=" + hotel.getHotel_id());
        return hotelDao.updateHotel(hotel);
    }
    public List<Hotel> getHotelsByLocation(String location, Double minRating, int page, int pageSize) throws Exception {
        int offset = (page - 1) * pageSize;
        return hotelDao.getHotelsByLocation(location, minRating, offset, pageSize);
    }

    public int getHotelCountByLocation(String location, Double minRating) throws Exception {
        return hotelDao.getHotelCountByLocation(location, minRating);
    }
    public List<Hotel> getActiveHotels() throws Exception {
        return hotelDao.getActiveHotels();
    }

}
