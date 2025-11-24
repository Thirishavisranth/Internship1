package servlet;

import com.google.gson.Gson;

import modules.AvailableRoomResult;
import services.BookingSearchService;


import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.util.List;
@WebServlet(name = "BookingSearchServlet", urlPatterns = "/api/bookings/searchAvailable")
public class BookingSearchServlet extends HttpServlet {
    private final BookingSearchService service = new BookingSearchService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String location = req.getParameter("location");
        String checkInStr = req.getParameter("check_in");
        String checkOutStr = req.getParameter("check_out");
        String membersStr = req.getParameter("members"); 

        if (location == null || checkInStr == null || checkOutStr == null || membersStr == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Missing required parameters\"}");
            return;
        }

        try {
            int members = Integer.parseInt(membersStr);
            Date checkIn = Date.valueOf(checkInStr);
            Date checkOut = Date.valueOf(checkOutStr);
            List<AvailableRoomResult> available = service.getAvailableRooms(location, checkIn, checkOut, members);
            resp.getWriter().write(gson.toJson(available));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
