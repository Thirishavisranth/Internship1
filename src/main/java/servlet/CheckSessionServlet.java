package servlet;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import com.google.gson.JsonObject;
import modules.User;

@WebServlet("/CheckSessionServlet")
public class CheckSessionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(CheckSessionServlet.class);

    public CheckSessionServlet() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        JsonObject jsonResponse = new JsonObject();

        if (session != null && session.getAttribute("user") != null) {
            User u = (User) session.getAttribute("user");

            jsonResponse.addProperty("status", "active");
            jsonResponse.addProperty("email", u.getEmail());
            jsonResponse.addProperty("role", u.getRole());

            logger.info("Active session - ID: " + session.getId());
        } else {
            jsonResponse.addProperty("status", "inactive");
            logger.info("No active session");
        }

        response.getWriter().write(jsonResponse.toString());
        response.getWriter().flush();
    }
}
