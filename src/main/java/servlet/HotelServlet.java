package servlet;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import com.google.gson.Gson;
import modules.Hotel;
import services.HotelService;
import java.io.InputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.UUID;

@WebServlet(name = "HotelServlet", urlPatterns = {
	    "/api/hotels/add",
	    "/api/hotels/getAll",
	    "/api/hotels/getById",
	    "/api/hotels/delete",
	    "/api/hotels/restore",
	    "/api/hotels/update",
	    "/api/hotels/searchByLocation",
	    "/api/hotels/getActive"
	    
	})

@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024L,         // 5MB
    maxRequestSize = 6 * 1024 * 1024L       // 6MB
)
public class HotelServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(HotelServlet.class);
    private final HotelService hotelService = new HotelService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/json;charset=UTF-8");
        logger.info("Servlet: /api/hotels/add POST received from {}");

        try {
            Part hotelPart = req.getPart("hotel");
            String hotelJson = null;
            if (hotelPart != null) {
                InputStream is = hotelPart.getInputStream();
                hotelJson = new String(is.readAllBytes(), "UTF-8");
            } else {
                hotelJson = req.getParameter("hotel");
            }

            logger.debug("Servlet: received hotel JSON -> {}");

            if (hotelJson == null || hotelJson.isBlank()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"hotel JSON missing\"}");
                return;
            }

            Hotel hotel = gson.fromJson(hotelJson, Hotel.class);
            logger.debug("Servlet: parsed Hotel object -> {}");

            Part imagePart = req.getPart("image");
            if (imagePart != null && imagePart.getSize() > 0) {
                logger.debug("Servlet: received image part name={}, size={}");
                try (InputStream is = imagePart.getInputStream()) {
                    byte[] bytes = is.readAllBytes();
                    hotel.setImage_data(bytes);
                    hotel.setImage_id(UUID.randomUUID());
                    hotel.setImage_hash(calcSHA256(bytes));
                    logger.debug("Servlet: image hash calculated: {}");
                }
            } else {
                logger.debug("Servlet: no image part present or size 0");
            }

            if (hotel.getRoom_types() == null || hotel.getRoom_types().startsWith("[")) {
                String raw = hotelJson;
                try {
                   
                    com.google.gson.JsonObject jsonObj = new com.google.gson.JsonParser().parse(hotelJson).getAsJsonObject();
                    if (jsonObj.has("room_types") && jsonObj.get("room_types").isJsonArray()) {
                        com.google.gson.JsonArray arr = jsonObj.get("room_types").getAsJsonArray();
                        String joined = "";
                        for (int i = 0; i < arr.size(); i++) {
                            joined += arr.get(i).getAsString();
                            if (i < arr.size() - 1) joined += ",";
                        }
                        hotel.setRoom_types(joined);
                    }
                } catch (Exception e) {
                    logger.warn("Failed to parse room_types array safely", e);
                }
            }

            logger.info("Servlet: saving hotel: name={}, floors={}, email={}, phone={}, room_types={}");

            int newId = hotelService.addHotel(hotel);

            String responseString = String.format("{\"status\":\"success\",\"hotel_id\":%d}", newId);
            resp.getWriter().write(responseString);
            logger.info("Servlet: response sent: {}");

        } catch (Exception ex) {
            logger.error("Servlet: error while saving hotel", ex);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(ex.getMessage());
        }
    }

    private String calcSHA256(byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
        	String path = req.getRequestURI();
            if (path.endsWith("/getAll")) {
                logger.info("Servlet: GET /api/hotels/getAll called");
                var list = hotelService.getAllHotels();
                String json = gson.toJson(list);
                resp.getWriter().write(json);
            } else if (path.endsWith("/getById")) {
                int id = Integer.parseInt(req.getParameter("id"));
                logger.info("Servlet: GET /api/hotels/getById?id=" + id);
                var hotel = hotelService.getHotelById(id);
                String json = gson.toJson(hotel);
                resp.getWriter().write(json);
            }
            else if (path.endsWith("/searchByLocation")) {
                String location = req.getParameter("location");
                int page = Integer.parseInt(req.getParameter("page"));
                int pageSize = Integer.parseInt(req.getParameter("pageSize"));
                String ratingStr = req.getParameter("minRating");
                Double minRating = (ratingStr != null && !ratingStr.isBlank()) ? Double.parseDouble(ratingStr) : null;

                logger.info("Servlet: GET /api/hotels/searchByLocation?location=" + location + "&minRating=" + minRating);

                var hotels = hotelService.getHotelsByLocation(location, minRating, page, pageSize);
                int total = hotelService.getHotelCountByLocation(location, minRating);

                java.util.Map<String, Object> responseMap = new java.util.HashMap<>();
                responseMap.put("hotels", hotels);
                responseMap.put("total", total);

                String json = gson.toJson(responseMap);
                resp.getWriter().write(json);
            }
            else if(path.endsWith("/getActive")) {
                var list = hotelService.getActiveHotels();
                resp.getWriter().write(gson.toJson(list));
            }
            else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
            }
        } catch (Exception e) {
            logger.error("Servlet: Error fetching hotels", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            logger.info("Servlet: DELETE /api/hotels/delete?id=" + id);
            boolean deleted = hotelService.deleteHotel(id);

            if (deleted) {
                resp.getWriter().write("{\"status\":\"success\",\"message\":\"Hotel deleted successfully\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"status\":\"error\",\"message\":\"Hotel not found\"}");
            }
        } catch (Exception e) {
            logger.error("Servlet: error deleting hotel", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String path = req.getServletPath();
            if (path.endsWith("/restore")) {
                int id = Integer.parseInt(req.getParameter("id"));
                logger.info("Servlet: PUT /api/hotels/restore?id=" + id);
                boolean restored = hotelService.restoreHotel(id);

                if (restored) {
                    resp.getWriter().write("{\"status\":\"success\",\"message\":\"Hotel restored successfully\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"status\":\"error\",\"message\":\"Hotel not found\"}");
                }
            } 
            else if (path.endsWith("/update")) {
                logger.info("Servlet: PUT /api/hotels/update called");

                try {
                    Part hotelPart = req.getPart("hotel");
                    String hotelJson = new String(hotelPart.getInputStream().readAllBytes(), "UTF-8");
                    Hotel hotel = gson.fromJson(hotelJson, Hotel.class);

                    Part imagePart = req.getPart("image");
                    if (imagePart != null && imagePart.getSize() > 0) {
                        byte[] bytes = imagePart.getInputStream().readAllBytes();
                        hotel.setImage_data(bytes);
                        hotel.setImage_id(UUID.randomUUID());
                        hotel.setImage_hash(calcSHA256(bytes));
                    }

                    if (hotelService.updateHotel(hotel)) {
                        resp.getWriter().write("{\"status\":\"success\",\"message\":\"Hotel updated successfully\"}");
                    } else {
                        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        resp.getWriter().write("{\"status\":\"error\",\"message\":\"Hotel not found\"}");
                    }

                } catch (Exception e) {
                    logger.error("Error updating hotel", e);
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
                }
            }
            else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid endpoint\"}");
            }
        } catch (Exception e) {
            logger.error("Servlet: error restoring hotel", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }


}