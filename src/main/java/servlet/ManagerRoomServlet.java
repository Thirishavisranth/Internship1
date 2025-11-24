package servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import modules.ManagerRoom;
import services.HotelService;
import services.ManagerRoomService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {
        "/api/manager/rooms/add",
        "/api/manager/rooms/my",
        "/api/manager/rooms/update",   
        "/api/manager/rooms/delete",
        "/api/manager/rooms/hotelMeta",
        "/api/manager/rooms/checkRoomNumber"

})
public class ManagerRoomServlet extends HttpServlet {
    private final ManagerRoomService service = new ManagerRoomService();
    private final Gson gson = new Gson();

    private String readBody(HttpServletRequest req) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder(); String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String path = req.getServletPath();
            if (path.endsWith("/add")) {
                ManagerRoom body = gson.fromJson(readBody(req), ManagerRoom.class);
                if (body == null || body.getManager_id() == null)
                    throw new Exception("manager_id is required");

                int newId = service.addRoomForManager(body.getManager_id(), body);
                resp.getWriter().write("{\"status\":\"success\",\"room_id\":" + newId + "}");
                return;
            }
            resp.setStatus(400);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"Invalid POST endpoint\"}");
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String path = req.getServletPath();
            
            if (path.endsWith("/my")) {
                String idStr = req.getParameter("manager_id");
                if (idStr == null) throw new Exception("manager_id is required");
                int managerId = Integer.parseInt(idStr);
                var list = service.getMyRooms(managerId);
                resp.getWriter().write(gson.toJson(list));
                return;
            }
            else if (path.endsWith("/hotelMeta")) {
                String idStr = req.getParameter("manager_id");
                if (idStr == null) throw new Exception("manager_id required");

                int managerId = Integer.parseInt(idStr);
                Integer hotelId = service.getHotelIdForManagerPublic(managerId);  

                if(hotelId == null) throw new Exception("Manager has no hotel assigned");

                var hotel = new HotelService().getHotelById(hotelId);

                JsonObject obj = new JsonObject();
                obj.addProperty("no_of_floors", hotel.getNo_of_floors());
                obj.addProperty("room_types", hotel.getRoom_types()); 
                obj.addProperty("capacityMin", 1);
                obj.addProperty("capacityMax", 6);

                resp.getWriter().write(obj.toString());
                return;
            }
            else if(path.endsWith("/checkRoomNumber")){
                String mgrId = req.getParameter("manager_id");
                String roomNum = req.getParameter("room_number");
                boolean exists = service.checkDuplicateRoom(Integer.parseInt(mgrId), Integer.parseInt(roomNum));
                resp.getWriter().write("{\"exists\":"+exists+"}");
                return;
            }
            resp.setStatus(400);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"Invalid GET endpoint\"}");
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String body = readBody(req);
            ManagerRoom r = gson.fromJson(body, ManagerRoom.class);
            if (r.getManager_id() == null || r.getRoom_id() == null)
                throw new Exception("manager_id and room_id are required");
            boolean ok = service.updateMyRoom(r.getManager_id(), r);
            resp.getWriter().write(ok ? "{\"status\":\"success\"}" : "{\"status\":\"error\",\"message\":\"Update failed\"}");
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int managerId = Integer.parseInt(req.getParameter("manager_id"));
            int roomId = Integer.parseInt(req.getParameter("room_id"));
            boolean ok = service.deleteMyRoom(managerId, roomId);
            resp.getWriter().write(ok ? "{\"status\":\"success\"}" : "{\"status\":\"error\",\"message\":\"Delete failed\"}");
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}

