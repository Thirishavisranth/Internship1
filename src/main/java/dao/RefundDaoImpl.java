package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import config.DBConnection;
import modules.Refund;


public class RefundDaoImpl implements RefundDao{

	private static final Logger logger = LogManager.getLogger(RefundDaoImpl.class);
	@Override
    public List<Refund> getAll() throws Exception {
        String sql = "SELECT * FROM hbs.M_D_REFUNDS ORDER BY refund_id DESC";
        List<Refund> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }
	
	private Refund map(ResultSet rs) throws SQLException {
        Refund t = new Refund();
        t.setRefund_id(rs.getInt("refund_id"));
        t.setPayment_id(rs.getInt("payment_id"));
        t.setBooking_id(rs.getInt("booking_id"));
        t.setRefund_amount(rs.getBigDecimal("refund_amount"));
        t.setRefund_date(rs.getTimestamp("refund_date"));
        t.setIs_deleted(rs.getBoolean("is_deleted"));
        t.setUpdated_at(rs.getTimestamp("updated_at"));
        
        return t;
    }
	
  public boolean delete(int id) throws Exception {
      String sql = "UPDATE hbs.M_D_REFUNDS SET is_deleted=1, updated_at=GETDATE() WHERE refund_id=?";
      try (Connection conn = DBConnection.getConnection();
           PreparedStatement ps = conn.prepareStatement(sql)) {
          ps.setInt(1, id);
          return ps.executeUpdate() > 0;
      }
  }

}