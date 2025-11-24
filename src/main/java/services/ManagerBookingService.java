package services;

import dao.ManagerBookingDao;

import java.util.*;

public class ManagerBookingService {

    private final ManagerBookingDao dao = new ManagerBookingDao();

    public Integer getAssignedHotelId(int managerId) throws Exception {
        return dao.getAssignedHotelId(managerId);
    }

    public List<Map<String, Object>> listBookings(int managerId) throws Exception {
        Integer hotelId = dao.getAssignedHotelId(managerId);
        if (hotelId == null || hotelId == 0) {
            throw new IllegalStateException("Manager has no hotel assigned.");
        }
        return dao.listBookingsForManager(hotelId);
    }

    public boolean updateStatus(int managerId, int bookingId, String newStatus) throws Exception {
        Integer hotelId = dao.getAssignedHotelId(managerId);
        if (hotelId == null || hotelId == 0) {
            throw new IllegalStateException("Manager has no hotel assigned.");
        }
        int rows = dao.updateStatusForManager(hotelId, bookingId, newStatus);
        return rows > 0;
    }
    public boolean deleteBooking(int managerId, int bookingId) throws Exception {
        Integer hotelId = dao.getAssignedHotelId(managerId);
        if (hotelId == null || hotelId == 0) {
            throw new IllegalStateException("Manager has no hotel assigned.");
        }
        int rows = dao.deleteBookingForManager(hotelId, bookingId);
        return rows > 0;
    }

}
