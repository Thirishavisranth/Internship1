package servlet;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.ServletException;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import com.google.gson.Gson;

import modules.Room;
import services.RoomService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "RoomServlet", urlPatterns = {
    "/api/rooms/add",
    "/api/rooms/getAll",
    "/api/rooms/getById",
    "/api/rooms/delete",
    "/api/rooms/restore",
    "/api/rooms/update",
    "/api/rooms/getByHotelId"
})
public class RoomServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(RoomServlet.class);
    private final RoomService roomService = new RoomService();
    private final Gson gson = new Gson();

    private String readRequestBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        // Add room
        resp.setContentType("application/json;charset=UTF-8");
        logger.info("Servlet: POST /api/rooms/add called");
        try {
            String roomJson = null;

            // 1) if content-type is application/json -> read raw body
            String contentType = req.getContentType();
            if (contentType != null && contentType.toLowerCase().contains("application/json")) {
                roomJson = readRequestBody(req);
            } else {
                // 2) try to get multipart/form-data part named "room"
                try {
                    Part roomPart = req.getPart("room");
                    if (roomPart != null) {
                        roomJson = new String(roomPart.getInputStream().readAllBytes(), "UTF-8");
                    }
                } catch (Exception e) {
                    // ignore, fallback to parameter
                }
                if (roomJson == null) roomJson = req.getParameter("room");
            }

            if (roomJson == null || roomJson.isBlank()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"room JSON missing\"}");
                return;
            }

            Room room = gson.fromJson(roomJson, Room.class);

            int newId = roomService.addRoom(room);
            resp.getWriter().write("{\"status\":\"success\",\"room_id\":" + newId + "}");
        } catch (Exception e) {
            logger.error("Error adding room", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String path = req.getServletPath();
            if (path.endsWith("/restore")) {
                int id = Integer.parseInt(req.getParameter("id"));
                logger.info("Servlet: PUT /api/rooms/restore?id=" + id);
                boolean restored = roomService.restoreRoom(id);
                if (restored) {
                    resp.getWriter().write("{\"status\":\"success\",\"message\":\"Room restored successfully\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"status\":\"error\",\"message\":\"Room not found\"}");
                }
                return;
            } else if (path.endsWith("/update")) {
                logger.info("Servlet: PUT /api/rooms/update called");
                try {
                    String roomJson = null;
                    String contentType = req.getContentType();
                    if (contentType != null && contentType.toLowerCase().contains("application/json")) {
                        roomJson = readRequestBody(req);
                    } else {
                        try {
                            Part roomPart = req.getPart("room");
                            if (roomPart != null) roomJson = new String(roomPart.getInputStream().readAllBytes(), "UTF-8");
                        } catch (Exception e) {
                            // ignore
                        }
                        if (roomJson == null) roomJson = req.getParameter("room");
                    }

                    if (roomJson == null || roomJson.isBlank()) {
                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        resp.getWriter().write("{\"error\":\"room JSON missing\"}");
                        return;
                    }

                    Room room = gson.fromJson(roomJson, Room.class);
                    if (room.getRoom_id() == null) {
                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        resp.getWriter().write("{\"error\":\"room_id is required for update\"}");
                        return;
                    }

                    boolean updated = roomService.updateRoom(room);
                    if (updated) {
                        resp.getWriter().write("{\"status\":\"success\",\"message\":\"Room updated successfully\"}");
                    } else {
                        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        resp.getWriter().write("{\"status\":\"error\",\"message\":\"Room or Hotel not found\"}");
                    }
                } catch (Exception e) {
                    logger.error("Error updating room", e);
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
                }
                return;
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
            }
        } catch (Exception e) {
            logger.error("Servlet: error in PUT", e);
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
                logger.info("Servlet: GET /api/rooms/getAll");
                var list = roomService.getAllRooms();
                String json = gson.toJson(list);
                resp.getWriter().write(json);
            } else if (path.endsWith("/getById")) {
                int id = Integer.parseInt(req.getParameter("id"));
                logger.info("Servlet: GET /api/rooms/getById?id=" + id);
                var room = roomService.getRoomById(id);
                String json = gson.toJson(room);
                resp.getWriter().write(json);
            } 
            else if (path.endsWith("/getByHotelId")) {
                String hotelIdStr = req.getParameter("hotel_id");

                if (hotelIdStr == null || hotelIdStr.isEmpty()) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"error\":\"hotel_id parameter missing\"}");
                    return;
                }

                try {
                    int hotelId = Integer.parseInt(hotelIdStr);
                    logger.info("Servlet: GET /api/rooms/getByHotelId?hotel_id=" + hotelId);

                    var rooms = roomService.getRoomsByHotelId(hotelId);
                    String json = gson.toJson(rooms);
                    resp.getWriter().write(json);

                } catch (NumberFormatException e) {
                    logger.error("Invalid hotel_id parameter", e);
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"error\":\"Invalid hotel_id format\"}");
                } catch (Exception e) {
                    logger.error("Servlet: error fetching rooms", e);
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
                }
            }

            else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
            }
        } catch (Exception e) {
            logger.error("Servlet: error fetching rooms", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            logger.info("Servlet: DELETE /api/rooms/delete?id=" + id);
            boolean deleted = roomService.deleteRoom(id);
            if (deleted) {
                resp.getWriter().write("{\"status\":\"success\",\"message\":\"Room deleted successfully\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"status\":\"error\",\"message\":\"Room not found\"}");
            }
        } catch (Exception e) {
            logger.error("Servlet: error deleting room", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    
}
