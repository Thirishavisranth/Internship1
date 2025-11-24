package services;

import java.sql.Date;
import java.util.List;
import dao.BookingSearchDao;
import modules.AvailableRoomResult;

public class BookingSearchService {
    private final BookingSearchDao dao = new BookingSearchDao();

    public List<AvailableRoomResult> getAvailableRooms(String location, Date checkIn, Date checkOut, int members) throws Exception {
        return dao.searchAvailableRooms(location, checkIn, checkOut, members);
    }
}
