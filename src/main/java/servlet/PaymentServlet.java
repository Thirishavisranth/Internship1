package servlet;

import com.google.gson.Gson;
import services.BookingFormService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = "/api/payments")
public class PaymentServlet extends HttpServlet {

    private final BookingFormService service = new BookingFormService();
    private final Gson gson = new Gson();
    
    private int intVal(Object val){
        return (int) Double.parseDouble(val.toString());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (BufferedReader reader = req.getReader()) {
            Map<?, ?> body = gson.fromJson(reader, Map.class);

            int bookingId = intVal(body.get("booking_id"));
            String paymentMode = body.get("payment_mode").toString();
            String txnId = body.get("transaction_id").toString();
            double amount = Double.parseDouble(body.get("amount_paid").toString());
            String paymentStatus = body.get("payment_status").toString();

            int paymentId = service.insertPayment(bookingId, paymentMode, txnId, amount, paymentStatus);

            Map<String, Object> out = new HashMap<>();
            if (paymentId > 0) {
                out.put("status", "success");
                out.put("payment_id", paymentId);
            } else {
                resp.setStatus(500);
                out.put("status", "error");
                out.put("message", "Payment insert failed");
            }
            resp.getWriter().write(gson.toJson(out));

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
