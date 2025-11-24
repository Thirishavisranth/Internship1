package servlet;

import java.io.IOException;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

import services.BookingFormService;

@WebServlet("/api/bookings/rate")
public class RateBookingServlet extends HttpServlet {

	BookingFormService service = new BookingFormService();
	Gson gson = new Gson();

	protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		var body = gson.fromJson(req.getReader(), Map.class);

		int bookingId = ((Double) body.get("booking_id")).intValue();
		double rating = Double.parseDouble(body.get("rating").toString());

		try {
			boolean ok = service.rateBooking(bookingId, rating);
			resp.getWriter().write("{\"status\":\"success\"}");
		} catch (Exception e) {
			resp.setStatus(500);
			resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
		}
	}
}
