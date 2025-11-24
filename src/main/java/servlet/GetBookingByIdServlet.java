package servlet;

import com.google.gson.Gson;
import services.BookingFormService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = "/api/bookings/getById")
public class GetBookingByIdServlet extends HttpServlet {

    private final BookingFormService service = new BookingFormService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String idParam = req.getParameter("booking_id");
        if (idParam == null) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"booking_id is required\"}");
            return;
        }

        try {
            int bookingId = Integer.parseInt(idParam);
            var map = service.getBookingById(bookingId);

            if (map == null) {
                resp.setStatus(404);
                resp.getWriter().write("{\"error\":\"Booking not found\"}");
                return;
            }

            resp.getWriter().write(gson.toJson(map));

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
