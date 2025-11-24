package servlet;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.ServletException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import modules.User;
import services.UserService;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet(name = "UserServlet", urlPatterns = {
		"/api/users/register",
		"/api/users/create",
		"/api/users/update",
		"/api/users/delete",
		"/api/users/restore",
		"/api/users/getAll",
		"/api/users/getById",
		"/api/users/search",
		"/api/users/getUnassignedManagers",
		"/api/users/getManagerHotelName"
})
public class UserServlet extends HttpServlet {
	private static final Logger logger = LogManager.getLogger(UserServlet.class);
	private final UserService userService = new UserService();
	private final Gson gson = new GsonBuilder().serializeNulls().create();

	private String readRequestBody(HttpServletRequest req) throws IOException {
		StringBuilder sb = new StringBuilder();
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null)
				sb.append(line);
		}
		return sb.toString();
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
		resp.setContentType("application/json;charset=UTF-8");
		String path = req.getServletPath();
		try {
			if (path.endsWith("/register")) {
				String json = readRequestBody(req);
				String result = userService.handleRegistration(json);
				resp.getWriter().write(result);
				return;
			}

			else if (path.endsWith("/create")) {
				String json = readRequestBody(req);
				User user = gson.fromJson(json, User.class);
				if (user.getPassword_hash() == null || user.getPassword_hash().isEmpty()) {
					resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					resp.getWriter().write("{\"error\":\"password_hash required\"}");
					return;
				}
				int id = userService.createUserAdmin(user);
				resp.getWriter().write("{\"status\":\"success\",\"user_id\":" + id + "}");
				return;
			}

			else {
				resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				resp.getWriter().write("{\"error\":\"Invalid POST endpoint\"}");
			}
		} catch (Exception e) {
			logger.error("POST error", e);
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
		}
	}

	
	@Override
	protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		resp.setContentType("application/json;charset=UTF-8");
		String path = req.getServletPath();
		try {
			if (path.endsWith("/update")) {
				String body = readRequestBody(req);
				User user = gson.fromJson(body, User.class);
				if (user.getUser_id() == null) {
					resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					resp.getWriter().write("{\"error\":\"user_id is required for update\"}");
					return;
				}
				boolean updated = userService.updateUser(user);
				if (updated)
					resp.getWriter().write("{\"status\":\"success\",\"message\":\"User updated successfully\"}");
				else {
					resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
					resp.getWriter().write("{\"error\":\"User not found or no changes\"}");
				}
				return;
			}

			else if (path.endsWith("/restore")) {
				int id = Integer.parseInt(req.getParameter("id"));
				boolean restored = userService.restoreUser(id);
				if (restored)
					resp.getWriter().write("{\"status\":\"success\",\"message\":\"User restored successfully\"}");
				else {
					resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
					resp.getWriter().write("{\"error\":\"User not found\"}");
				}
				return;
			}

			else {
				resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				resp.getWriter().write("{\"error\":\"Invalid PUT endpoint\"}");
			}
		} catch (Exception e) {
			logger.error("PUT error", e);
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
		}
	}

	
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		resp.setContentType("application/json;charset=UTF-8");
		String path = req.getServletPath();
		try {
			if (path.endsWith("/getAll")) {
				String role = req.getParameter("role"); 
				int page = parseIntOrDefault(req.getParameter("page"), 1);
				int pageSize = parseIntOrDefault(req.getParameter("pageSize"), 10);
				logger.info("GET /getAll role=" + role + " page=" + page);

				List<User> users = userService.getAllUsers();
				
				if (role != null && !role.isEmpty()) {
					users.removeIf(u -> u.getRole() == null ||
							!u.getRole().equalsIgnoreCase(role.trim()));
				}

				
				int fromIndex = (page - 1) * pageSize;
				int toIndex = Math.min(fromIndex + pageSize, users.size());
				List<User> paginated = users.subList(
						Math.min(fromIndex, users.size()), Math.min(toIndex, users.size()));

				resp.getWriter().write(gson.toJson(paginated));
				return;
			}

			else if (path.endsWith("/getById")) {
				int id = Integer.parseInt(req.getParameter("id"));
				User user = userService.getUserById(id);
				resp.getWriter().write(gson.toJson(user));
				return;
			}

			else if (path.endsWith("/search")) {
				String keyword = req.getParameter("keyword");
				if (keyword == null)
					keyword = "";
				String role = req.getParameter("role");
				int page = parseIntOrDefault(req.getParameter("page"), 1);
				int pageSize = parseIntOrDefault(req.getParameter("pageSize"), 10);
				logger.info("GET /search keyword=" + keyword + " role=" + role);

				List<User> users = userService.searchUsers(keyword, page, pageSize);
				if (role != null && !role.isEmpty()) {
					users.removeIf(u -> u.getRole() == null ||
							!u.getRole().equalsIgnoreCase(role.trim()));
				}

				resp.getWriter().write(gson.toJson(users));
				return;
			}
			else if (path.endsWith("/getUnassignedManagers")) {
			    List<User> list = userService.getUnassignedManagers();
			    resp.getWriter().write(gson.toJson(list));
			    return;
			}
			else if(path.endsWith("/getManagerHotelName")){
			    int id = Integer.parseInt(req.getParameter("id"));
			    String name = userService.getManagerHotelName(id);
			    resp.getWriter().write("{\"hotel_name\":\""+ (name==null?"Not Assigned":name) +"\"}");
			    return;
			}
			else {
				resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				resp.getWriter().write("{\"error\":\"Invalid GET endpoint\"}");
			}
		} catch (Exception e) {
			logger.error("GET error", e);
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
		}
	}

	@Override
	protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		resp.setContentType("application/json;charset=UTF-8");
		try {
			int id = Integer.parseInt(req.getParameter("id"));
			boolean deleted = userService.deleteUser(id);
			if (deleted)
				resp.getWriter().write("{\"status\":\"success\",\"message\":\"User deleted successfully\"}");
			else {
				resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
				resp.getWriter().write("{\"error\":\"User not found\"}");
			}
		} catch (Exception e) {
			logger.error("DELETE error", e);
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
		}
	}

	private int parseIntOrDefault(String s, int def) {
		try {
			return Integer.parseInt(s);
		} catch (Exception e) {
			return def;
		}
	}
}
