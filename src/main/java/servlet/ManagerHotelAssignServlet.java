package servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import services.UserService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

@WebServlet("/api/manager/assignHotel")
public class ManagerHotelAssignServlet extends HttpServlet {
    private final UserService userService = new UserService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8))) {
            JsonObject body = gson.fromJson(br, JsonObject.class);
            int managerId = body.get("manager_id").getAsInt();
            int hotelId = body.get("hotel_id").getAsInt();

            boolean ok = userService.assignHotel(managerId, hotelId);
            if (ok) resp.getWriter().write("{\"status\":\"success\",\"message\":\"Hotel assigned successfully\"}");
            else    resp.getWriter().write("{\"status\":\"error\",\"message\":\"Assign failed (check manager/hotel)\"}");
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
