package servlet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import modules.User;
import services.UserService;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final Logger logger = LogManager.getLogger(LoginServlet.class);
	private final UserService userService =new UserService();

    public LoginServlet() {
        super();       
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.getWriter().append("Served at: ").append(request.getContextPath());
		
	}
	
	 @Override
	    protected void doOptions(HttpServletRequest request, HttpServletResponse response) throws IOException {
	        setCorsHeaders(request, response);
	        response.setStatus(HttpServletResponse.SC_OK);
	    }
		
	 
	 @Override
	 protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
	     setCorsHeaders(request, response);
	     response.setContentType("application/json;charset=UTF-8");
	     PrintWriter out = response.getWriter();
	     try {
	         BufferedReader reader = request.getReader();
	         StringBuilder sb = new StringBuilder();
	         String line;
	         while ((line = reader.readLine()) != null) sb.append(line);
	         String json = sb.toString().trim();

	         Gson gson = new Gson();
	         JsonObject jsonObj = gson.fromJson(json, JsonObject.class);
	         String email = jsonObj.get("email").getAsString();
	         String password = jsonObj.get("password").getAsString();

	         User user = userService.validateUser(email, password);

	         if (user != null) {
	             HttpSession session = request.getSession(true);
	             session.setAttribute("user", user);
	             session.setAttribute("role", user.getRole());
	             session.setMaxInactiveInterval(30 * 60); 

	             JsonObject res = new JsonObject();
	             res.addProperty("status", "success");
	             res.addProperty("message", "Login successful!");
	             res.addProperty("role", user.getRole().toUpperCase());

	             JsonObject userJson = new JsonObject();
	             userJson.addProperty("id", user.getUser_id());
	             userJson.addProperty("name", user.getFull_name());
	             userJson.addProperty("email", user.getEmail());
	             userJson.addProperty("hotel_id", user.getHotel_id());


	             res.add("user", userJson);

	             out.write(res.toString());

	             logger.info("User logged in: " + email + " with role: " + user.getRole());
	         } else {
	             out.write("{\"status\":\"error\",\"message\":\"Invalid email or password.\"}");
	             logger.info("Login failed for email: " + email);
	         }

	     } catch (Exception e) {
	         e.printStackTrace();
	         out.write("{\"status\":\"error\",\"message\":\"Internal server error.\"}");
	     }
	 }
	    private void setCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
	        response.setHeader("Access-Control-Allow-Origin", "http://127.0.0.1:5500"); 
	        response.setHeader("Access-Control-Allow-Credentials", "true");
	        response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
	        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
	    }
}