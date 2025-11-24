package services;
import dao.BookingFormDao;
import modules.BookingForm;
import modules.TicketData;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
public class BookingFormService {
    private final BookingFormDao dao = new BookingFormDao();
	/*
	 * public int saveBooking(BookingForm booking) throws Exception { return
	 * dao.createBooking(booking); }
	 */

    public List<Map<String, Object>> getAvailableRoomTypes(int hotelId, Date checkIn, Date checkOut) throws Exception {
        return dao.getAvailableRoomTypes(hotelId, checkIn, checkOut);
    }

    public List<Map<String, Object>> getAvailableRoomNumbers(int hotelId, String roomType, Date checkIn, Date checkOut) throws Exception {
        return dao.getAvailableRoomNumbers(hotelId, roomType, checkIn, checkOut);
    }
    public List<Map<String, Object>> getBookingsByUser(String email) throws Exception {
    	List<Map<String,Object>> list = dao.getBookingsByUser(email);
    	for(Map<String,Object> b : list){
    	    if("PENDING".equals(b.get("status"))){
    	        Timestamp ts = (Timestamp)b.get("created_at");
    	        long diff = java.time.Duration.between(ts.toLocalDateTime(), java.time.LocalDateTime.now()).toMinutes();
    	        if(diff > 30){
    	            dao.updateBookingStatus((Integer)b.get("booking_id"), "CANCELLED");
    	            b.put("status","CANCELLED");
    	        }
    	    }
    	}

        return list;
    }
    
    public TicketData getTicketData(int bookingId) throws Exception {
        TicketData t = dao.getTicketCore(bookingId);
        if (t == null) return null;
        t.members = dao.getMembersByBooking(bookingId);
        return t;
    }
	public int createBookingPending(int userId, int hotelId, int roomId, Date checkIn, Date checkOut, int totalMembers,
			double totalAmount) throws Exception {
		return dao.createBookingPending(userId, hotelId, roomId, checkIn, checkOut, totalMembers, totalAmount);
	}

	public void insertMembers(int bookingId, List<Map<String, Object>> members) throws Exception {
		dao.insertMembers(bookingId, members);
	}

	public int insertPayment(int bookingId, String paymentMode, String txnId, double amountPaid, String paymentStatus)
			throws Exception {
		return dao.insertPayment(bookingId, paymentMode, txnId, amountPaid, paymentStatus);
	}

	public int updateBookingStatus(int bookingId, String status) throws Exception {
		return dao.updateBookingStatus(bookingId, status);
	}

	public Map<String, Object> getBookingById(int bookingId) throws Exception {
		return dao.getBookingById(bookingId);
	}
	
	public int rescheduleBooking(int bookingId, Date newCheckIn, Date newCheckOut) throws Exception {
	    return dao.rescheduleBooking(bookingId, newCheckIn, newCheckOut);
	}
	
	public void autoReleaseRoomsIfCheckoutPassed() throws Exception {
	    dao.autoReleaseRoomsIfCheckoutPassed();
	}
	
	public Map<String,Object> cancelBookingAndRefund(int bookingId) throws Exception {
	    return dao.cancelBookingAndRefund(bookingId);
	}
	public boolean updateRating(int bookingId, double rating) throws Exception {
	    return dao.updateRating(bookingId, rating);
	}

	public boolean rateBooking(int bookingId, double rating) throws Exception {
	    int hotelId = dao.getHotelIdByBookingId(bookingId);
	    boolean ok = dao.updateBookingRating(bookingId, rating);
	    if(ok) dao.recalcHotelRating(hotelId);
	    return ok;
	}

	public int getHotelIdByBookingId(int bookingId) throws Exception {
	    return dao.getHotelIdByBookingId(bookingId);
	}
	public Map<String,Object> getBookingSummary(int bookingId) throws Exception {
	    Map<String,Object> base = dao.getBookingSummary(bookingId);
	    if(base == null) return null;
	    base.put("members", dao.getMembersByBooking(bookingId));
	    return base;
	}

}
