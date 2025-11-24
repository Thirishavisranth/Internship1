package servlet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import dao.UserDao;
import modules.User;
import services.UserService;
import utils.PasswordUtils;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	public RegisterServlet() {
		super();
	}
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
	    response.getWriter().write("RegisterServlet is working!");
	    response.getWriter().append("Served at: ").append(request.getContextPath());
	}
	    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
	        response.setHeader("Access-Control-Allow-Origin", "*"); 
	        response.setContentType("application/json");
	        PrintWriter out = response.getWriter();
	        try {
	            BufferedReader reader = request.getReader();
	            StringBuilder sb = new StringBuilder();
	            String line;
	            while ((line = reader.readLine()) != null) sb.append(line);
	            String json = sb.toString();
	            UserService userService =new UserService();
	            String result=userService.handleRegistration(json);
	            out.write(result);
	        } catch (Exception e) {
	            e.printStackTrace();
	            out.write("{\"status\":\"error\",\"message\":\"Internal server error.\"}");
	        }
	    }
	}
	
