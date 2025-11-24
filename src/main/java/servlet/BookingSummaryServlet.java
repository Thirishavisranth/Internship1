package servlet;

import com.google.gson.Gson;
import services.BookingFormService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/bookings/summary")
public class BookingSummaryServlet extends HttpServlet {

    private final BookingFormService service = new BookingFormService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        try {
            int bookingId = Integer.parseInt(req.getParameter("booking_id"));
            var result = service.getBookingSummary(bookingId);
            resp.getWriter().write(gson.toJson(result));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\""+e.getMessage()+"\"}");
        }
    }
}
