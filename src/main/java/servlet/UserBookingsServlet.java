package servlet;

import com.google.gson.Gson;
import services.BookingFormService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = "/api/bookings/user")
public class UserBookingsServlet extends HttpServlet {

    private final BookingFormService service = new BookingFormService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String email = req.getParameter("email");
        if(email == null || email.trim().isEmpty()) {
            resp.getWriter().write("[]");
            return;
        }

        try {
        	service.autoReleaseRoomsIfCheckoutPassed();
            var bookings = service.getBookingsByUser(email);
            resp.getWriter().write(gson.toJson(bookings));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\""+e.getMessage()+"\"}");
        }
    }
}
