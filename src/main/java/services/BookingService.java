package services;

import dao.BookingDaoImpl;
import modules.Booking;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import java.util.List;

public class BookingService {
    private static final Logger logger = LogManager.getLogger(BookingService.class);
    private final BookingDaoImpl bookingDao = new BookingDaoImpl();

    public int createBooking(Booking booking) throws Exception {
        logger.info("Service: creating booking for user_id=" + booking.getUser_id());
        return bookingDao.addBooking(booking);
    }

    public List<Booking> getAllBookings() throws Exception {
        return bookingDao.getAllBookings();
    }

    public Booking getBookingById(int id) throws Exception {
        return bookingDao.getBookingById(id);
    }

    public boolean updateBooking(Booking booking) throws Exception {
        return bookingDao.updateBooking(booking);
    }

    public boolean deleteBooking(int id) throws Exception {
        return bookingDao.deleteBooking(id);
    }

    public boolean restoreBooking(int id) throws Exception {
        return bookingDao.restoreBooking(id);
    }

	
}
