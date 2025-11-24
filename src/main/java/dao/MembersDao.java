package dao;
import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import modules.Member;
public class MembersDao {
    public int bulkInsert(int bookingId, List<Member> members) throws Exception {
    	String sql =
    	        "INSERT INTO hbs.M_D_MEMBERS (booking_id, full_name, age) " +
    	        "VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
        for (Member m : members) {
                ps.setInt(1, bookingId);
                ps.setString(2, m.getFull_name());
                ps.setInt(3, m.getAge());
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            return results.length; 
        }
    }
}
