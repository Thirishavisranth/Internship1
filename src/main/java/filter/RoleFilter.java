//package filter;
//
//import java.io.IOException;
//import javax.servlet.*;
//import javax.servlet.annotation.WebFilter;
//import javax.servlet.http.*;
//
//import modules.User;
//import org.apache.log4j.Logger;
//
//@WebFilter("/*")
//public class RoleFilter implements Filter {
//
//    private static final Logger logger = Logger.getLogger(RoleFilter.class);
//
//    @Override
//    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
//            throws IOException, ServletException {
//
//        HttpServletRequest request = (HttpServletRequest) req;
//        HttpServletResponse response = (HttpServletResponse) res;
//        
//
//        String uri = request.getRequestURI();
//        HttpSession session = request.getSession(false);
//
//        User user = (session != null) ? (User) session.getAttribute("user") : null;
//        String role = (user != null) ? user.getRole() : null;
//
//        logger.info("Requested URI: " + uri);
//        logger.info("Current role: " + role);
//        logger.info("Session: " + (session != null ? session.getId() : "No session"));
//
//        boolean isPublic =
//                uri.endsWith("login.html") ||
//                uri.endsWith("register.html") ||
//                uri.contains("/LoginServlet") ||
//                uri.contains("/index.html") ||
//                uri.contains("/RegisterServlet") ||
//                uri.contains("/CheckSessionServlet") ||
//                uri.contains("/LogoutServlet") ||
//                uri.contains("/css/") ||
//                uri.contains("/js/") ||
//                uri.contains("/images/");
//
//        if (isPublic) {
//            logger.info("Public resource, allowed: " + uri);
//            chain.doFilter(req, res);
//            return;
//        }
//
//        if (role == null) {
//            logger.warn("No role found. Redirecting to login page.");
//            response.sendRedirect(request.getContextPath() + "/Frontend/html/pages/login.html");
//            return;
//        }
//
//        if (uri.contains("admin.html") && !"ADMIN".equalsIgnoreCase(role)) {
//            logger.warn("Access denied for non-admin user: " + role);
//            response.sendRedirect(request.getContextPath() + "/Frontend/html/pages/pageNotFound.html");
//            return;
//        }
//
//        if (uri.contains("manager.html") && !"MANAGER".equalsIgnoreCase(role)) {
//            logger.warn("Access denied for non-manager user: " + role);
//            response.sendRedirect(request.getContextPath() + "/Frontend/html/pages/pageNotFound.html");
//            return;
//        }
//
//        if (uri.contains("index.html") && !"USER".equalsIgnoreCase(role)) {
//            logger.warn("Access denied for non-user: " + role);
//            response.sendRedirect(request.getContextPath() + "/Frontend/html/pages/pageNotFound.html");
//            return;
//        }
//
//
//        logger.info("Access allowed, continuing chain...");
//        chain.doFilter(req, res);
//    }
//
//    @Override
//    public void init(FilterConfig filterConfig) {}
//
//    @Override
//    public void destroy() {}
//}
