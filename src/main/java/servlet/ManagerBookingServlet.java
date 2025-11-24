package servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import services.ManagerBookingService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {
        "/api/manager/bookings",         
        "/api/manager/bookings/status",
        "/api/manager/bookings/delete" 
})
public class ManagerBookingServlet extends HttpServlet {

    private final ManagerBookingService service = new ManagerBookingService();
    private final Gson gson = new GsonBuilder().serializeNulls().create();

    private static final Set<String> ALLOWED_STATUSES = new HashSet<>(Arrays.asList(
            "PENDING", "BOOKED", "CHECKED_IN", "CHECKED_OUT", "CANCELLED"
    ));

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String path = req.getServletPath();
        try {
            if (path.endsWith("/bookings")) {
                int managerId = Integer.parseInt(req.getParameter("manager_id"));
                var data = service.listBookings(managerId);
                resp.getWriter().write(gson.toJson(data));
            } else {
                resp.setStatus(404);
                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
            }
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + sanitize(e.getMessage()) + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String path = req.getServletPath();
        try {
            if (path.endsWith("/status")) {
                String body;
                try (BufferedReader br = req.getReader()) {
                    body = br.lines().collect(Collectors.joining(System.lineSeparator()));
                }
                Map<?, ?> json = gson.fromJson(body, Map.class);
                int managerId = toInt(json.get("manager_id"));
                int bookingId = toInt(json.get("booking_id"));
                String newStatus = Objects.toString(json.get("status"), "").toUpperCase(Locale.ROOT);

                if (!ALLOWED_STATUSES.contains(newStatus)) {
                    resp.setStatus(400);
                    resp.getWriter().write("{\"status\":\"error\",\"message\":\"Invalid status\"}");
                    return;
                }

                boolean ok = service.updateStatus(managerId, bookingId, newStatus);
                if (ok) {
                    resp.getWriter().write("{\"status\":\"success\",\"message\":\"Status updated\"}");
                } else {
                    resp.setStatus(404);
                    resp.getWriter().write("{\"status\":\"error\",\"message\":\"Booking not found or not editable\"}");
                }
            } else {
                resp.setStatus(404);
                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
            }
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + sanitize(e.getMessage()) + "\"}");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String path = req.getServletPath();
        try {
            if (path.endsWith("/delete")) {
                int bookingId = Integer.parseInt(req.getParameter("booking_id"));
                int managerId = Integer.parseInt(req.getParameter("manager_id"));

                boolean ok = service.deleteBooking(managerId, bookingId);
                if (ok) {
                    resp.getWriter().write("{\"status\":\"success\",\"message\":\"Booking deleted successfully\"}");
                } else {
                    resp.setStatus(404);
                    resp.getWriter().write("{\"status\":\"error\",\"message\":\"Booking not found or already deleted\"}");
                }
            } else {
                resp.setStatus(404);
                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
            }
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + sanitize(e.getMessage()) + "\"}");
        }
    }
    private int toInt(Object o) {
        if (o == null) return 0;
        try { return (int) Double.parseDouble(o.toString()); } catch (Exception e) { return Integer.parseInt(o.toString()); }
    }

    private String sanitize(String s) {
        return s == null ? "" : s.replace("\"","'");
    }
}
