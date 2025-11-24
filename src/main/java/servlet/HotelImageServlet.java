package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import config.DBConnection;


@WebServlet("/api/hotels/image")
public class HotelImageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int hotelId = Integer.parseInt(req.getParameter("id"));

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT image_data FROM hbs.M_D_HOTELS WHERE hotel_id=?")) {

            ps.setInt(1, hotelId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                byte[] imgBytes = rs.getBytes("image_data");
                resp.setContentType("image/jpeg");
                resp.getOutputStream().write(imgBytes);
            }
        } catch(Exception e){
            e.printStackTrace();
        }
    }
}
