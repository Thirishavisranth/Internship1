package servlet;

import com.google.gson.Gson;
import modules.Booking;
import services.BookingService;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet(name = "BookingServlet", urlPatterns = {
    "/api/bookings/add",
    "/api/bookings/getAll",
    "/api/bookings/get/getById",
    "/api/bookings/update",
    "/api/bookings/delete",
    "/api/bookings/restore"
})
public class BookingServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(BookingServlet.class);
    private final BookingService bookingService = new BookingService();
    private final Gson gson = new Gson();

    private String readBody(HttpServletRequest req) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String body = readBody(req);
            Booking b = gson.fromJson(body, Booking.class);
            int newId = bookingService.createBooking(b);
            resp.getWriter().write("{\"status\":\"success\",\"booking_id\":" + newId + "}");
        } catch (Exception e) {
            logger.error("Error adding booking", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String path = req.getServletPath();
        try {
            if (path.endsWith("/getAll")) {
                List<Booking> list = bookingService.getAllBookings();
                resp.getWriter().write(gson.toJson(list));
            } else if (path.endsWith("/getById")) {
                int id = Integer.parseInt(req.getParameter("id"));
                Booking b = bookingService.getBookingById(id);
                resp.getWriter().write(gson.toJson(b));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
            }
        } catch (Exception e) {
            logger.error("Error fetching booking(s)", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String body = readBody(req);
            Booking b = gson.fromJson(body, Booking.class);
            boolean updated = bookingService.updateBooking(b);
            resp.getWriter().write("{\"status\":\"" + (updated ? "success" : "error") + "\"}");
        } catch (Exception e) {
            logger.error("Error updating booking", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean deleted = bookingService.deleteBooking(id);
            resp.getWriter().write("{\"status\":\"" + (deleted ? "success" : "error") + "\"}");
        } catch (Exception e) {
            logger.error("Error deleting booking", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
