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

@WebServlet(urlPatterns="/api/bookings/cancel")
public class CancelBookingServlet extends HttpServlet {

    private BookingFormService service = new BookingFormService();
    private Gson gson = new Gson();

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        Map<String,Object> body = gson.fromJson(req.getReader(), Map.class);

        int bookingId = (int) Double.parseDouble(body.get("booking_id").toString());

        try{
        	resp.setContentType("application/json");
            Map<String,Object> result = service.cancelBookingAndRefund(bookingId);
            resp.getWriter().write(gson.toJson(result));
        }catch(Exception e){
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\""+e.getMessage()+"\"}");
        }
    }
}
