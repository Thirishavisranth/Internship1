package servlet;

import com.google.gson.Gson;
import services.BookingFormService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = "/api/bookings/reschedule")
public class RescheduleBookingServlet extends HttpServlet {

    private final BookingFormService service = new BookingFormService();
    private final Gson gson = new Gson();

    private int intVal(Object val){
        return (int) Double.parseDouble(val.toString());
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        try (BufferedReader reader = req.getReader()) {
            Map<?,?> body = gson.fromJson(reader, Map.class);
            if (body == null) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Body required\"}");
                return;
            }

            int bookingId = intVal(body.get("booking_id"));
            String ci = body.get("new_check_in").toString();   
            String co = body.get("new_check_out").toString();

            Date newCheckIn = Date.valueOf(ci);
            Date newCheckOut = Date.valueOf(co);

            if (newCheckOut.before(newCheckIn)) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Check-out must be equal or after check-in\"}");
                return;
            }

            int updated = service.rescheduleBooking(bookingId, newCheckIn, newCheckOut);

            Map<String,Object> out = new HashMap<>();
            if (updated == 1) {
                out.put("status","success");
                out.put("message","Booking rescheduled");
            } else if (updated == -1) {
                resp.setStatus(409);
                out.put("status","conflict");
                out.put("message","No Rooms is available in given dates!");
            } else {
                resp.setStatus(404);
                out.put("status","error");
                out.put("message","Booking not found / not eligible");
            }
            resp.getWriter().write(gson.toJson(out));

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\""+e.getMessage()+"\"}");
        }
    }
}
