package servlet;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;

import modules.Transaction;
import services.TransactionService;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

@WebServlet(name = "TransactionServlet", urlPatterns = {
    "/api/transactions/credit",
    "/api/transactions/update",
    "/api/transactions/delete",
    "/api/transactions/restore",
    "/api/transactions/getAll",
    "/api/transactions/getById",
    "/api/transactions/getByBooking"
})
public class TransactionServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(TransactionServlet.class);
    private final TransactionService service = new TransactionService();
    private final Gson gson = new Gson();

    private String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String path = req.getServletPath();
            if (path.endsWith("/credit")) {
                String json = readBody(req);
                Transaction t = gson.fromJson(json, Transaction.class);
                int id = service.credit(t);
                resp.getWriter().write("{\"status\":\"success\",\"payment_id\":" + id +
                        ",\"transaction_id\":\"" + t.getTransaction_id() + "\"}");
                return;
            }
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid POST endpoint\"}");
        } catch (Exception e) {
            logger.error("Error in credit operation", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String json = readBody(req);
            Transaction t = gson.fromJson(json, Transaction.class);
            boolean updated = service.update(t);
            if (updated)
                resp.getWriter().write("{\"status\":\"success\",\"message\":\"Transaction updated successfully\"}");
            else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Transaction not found\"}");
            }
        } catch (Exception e) {
            logger.error("Error updating transaction", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String path = req.getServletPath();
            if (path.endsWith("/getAll")) {
                var list = service.getAll();
                resp.getWriter().write(gson.toJson(list));
            } else if (path.endsWith("/getById")) {
                int id = Integer.parseInt(req.getParameter("id"));
                var t = service.getById(id);
                resp.getWriter().write(gson.toJson(t));
            } else if (path.endsWith("/getByBooking")) {
                int bookingId = Integer.parseInt(req.getParameter("booking_id"));
                var list = service.getByBookingId(bookingId);
                resp.getWriter().write(gson.toJson(list));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid GET endpoint\"}");
            }
        } catch (Exception e) {
            logger.error("Error fetching transactions", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean deleted = service.delete(id);
            if (deleted)
                resp.getWriter().write("{\"status\":\"success\",\"message\":\"Transaction deleted successfully\"}");
            else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Transaction not found\"}");
            }
        } catch (Exception e) {
            logger.error("Error deleting transaction", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
