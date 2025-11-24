package servlet;

import com.google.gson.Gson;
import services.BookingFormService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

@WebServlet(urlPatterns = "/api/bookings/updateStatus")
public class UpdateBookingStatusServlet extends HttpServlet {

    private final BookingFormService service = new BookingFormService();
    private final Gson gson = new Gson();
    private int intVal(Object val){
        return (int) Double.parseDouble(val.toString());
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        try (BufferedReader reader = req.getReader()) {
            Map<?, ?> body = gson.fromJson(reader, Map.class);

            if (body == null || !body.containsKey("booking_id") || !body.containsKey("status")) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"booking_id and status are required\"}");
                return;
            }

            int bookingId = intVal(body.get("booking_id"));
            String status = body.get("status").toString(); 

            int updated = service.updateBookingStatus(bookingId, status);

            if (updated == 1) resp.getWriter().write("{\"status\":\"success\"}");
            else {
                resp.setStatus(404);
                resp.getWriter().write("{\"error\":\"Booking not found or not updated\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
