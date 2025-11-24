package servlet;

import com.google.gson.Gson;
import modules.BookingForm;
import services.BookingFormService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = {
	    "/api/bookingform",
	    "/api/bookingform/availableRoomTypes",
	    "/api/bookingform/availableRoomNumbers"
	})
	public class BookingFormServlet extends HttpServlet {
	    private final BookingFormService service = new BookingFormService();
	    private final Gson gson = new Gson();

	    private int intVal(Object val){
	        return (int) Double.parseDouble(val.toString());
	    }
	    
	    @Override
	    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
	        resp.setContentType("application/json;charset=UTF-8");
	        String path = req.getServletPath();

	        try {
	            if (path.endsWith("/availableRoomTypes")) {
	                int hotelId = Integer.parseInt(req.getParameter("hotel_id"));
	                Date checkIn = Date.valueOf(req.getParameter("check_in"));
	                Date checkOut = Date.valueOf(req.getParameter("check_out"));
	                var data = service.getAvailableRoomTypes(hotelId, checkIn, checkOut);
	                resp.getWriter().write(gson.toJson(data));
	            } else if (path.endsWith("/availableRoomNumbers")) {
	                int hotelId = Integer.parseInt(req.getParameter("hotel_id"));
	                String roomType = req.getParameter("room_type");
	                Date checkIn = Date.valueOf(req.getParameter("check_in"));
	                Date checkOut = Date.valueOf(req.getParameter("check_out"));
	                var data = service.getAvailableRoomNumbers(hotelId, roomType, checkIn, checkOut);
	                resp.getWriter().write(gson.toJson(data));
	            } else {
	                resp.setStatus(404);
	                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
	            }
	        } catch (Exception e) {
	            resp.setStatus(500);
	            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
	        }
	    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        try (BufferedReader reader = req.getReader()) {
            Map<?, ?> body = gson.fromJson(reader, Map.class);

            int userId = intVal(body.get("user_id"));
            int hotelId = intVal(body.get("hotel_id"));
            int roomId = intVal(body.get("room_id"));
            String cin = body.get("check_in_date").toString();   
            String cout = body.get("check_out_date").toString();
            int totalMembers = intVal(body.get("total_members"));
            double totalAmount = Double.parseDouble(body.get("total_amount").toString());

            Date checkIn = Date.valueOf(cin);
            Date checkOut = Date.valueOf(cout);

            int bookingId = service.createBookingPending(userId, hotelId, roomId, checkIn, checkOut, totalMembers, totalAmount);

            Map<String, Object> out = new HashMap<>();
            if (bookingId > 0) {
                out.put("status", "success");
                out.put("booking_id", bookingId);
            } else {
                resp.setStatus(500);
                out.put("status", "error");
                out.put("message", "Booking create failed");
            }
            resp.getWriter().write(gson.toJson(out));

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
