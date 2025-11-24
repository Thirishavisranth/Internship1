package dao;

import java.util.List;
import modules.Booking;

public interface BookingDao {
    int addBooking(Booking booking) throws Exception;
    Booking getBookingById(int bookingId) throws Exception;
    List<Booking> getAllBookings() throws Exception;
    boolean updateBooking(Booking booking) throws Exception;
    boolean deleteBooking(int id) throws Exception;
    boolean restoreBooking(int id) throws Exception;
}
