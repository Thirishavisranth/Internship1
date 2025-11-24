package dao;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import config.DBConnection;
import modules.Transaction;

public class TransactionDaoImpl implements TransactionDao {
    private static final Logger logger = LogManager.getLogger(TransactionDaoImpl.class);

    private static final String INSERT_SQL =
        "INSERT INTO hbs.M_D_PAYMENTS (booking_id, payment_mode, transaction_id, amount_paid, payment_status, payment_date, is_refunded, is_deleted, created_at) " +
        "VALUES (?, ?, ?, ?, ?, GETDATE(), 0, 0, GETDATE())";

    private String generateTransactionId(Connection conn) throws SQLException {
        String prefix = "TXN" + new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
        String checkSql = "SELECT COUNT(*) FROM hbs.M_D_PAYMENTS WHERE transaction_id LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, prefix + "%");
            ResultSet rs = ps.executeQuery();
            int count = 0;
            if (rs.next()) count = rs.getInt(1);
            return prefix + String.format("%03d", count + 1);
        }
    }

    @Override
    public int save(Transaction t) throws Exception {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            String txnId = generateTransactionId(conn);
            t.setTransaction_id(txnId);

            ps.setObject(1, t.getBooking_id());
            ps.setString(2, t.getPayment_mode());
            ps.setString(3, txnId);
            ps.setBigDecimal(4, t.getAmount_paid() != null ? t.getAmount_paid() : BigDecimal.ZERO);
            ps.setString(5, t.getPayment_status() != null ? t.getPayment_status() : "PENDING");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
            return -1;
        }
    }

    @Override
    public boolean update(Transaction t) throws Exception {
        String sql = "UPDATE hbs.M_D_PAYMENTS SET payment_mode=?, amount_paid=?, payment_status=?, is_refunded=?, updated_at=GETDATE() WHERE payment_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getPayment_mode());
            ps.setBigDecimal(2, t.getAmount_paid());
            ps.setString(3, t.getPayment_status());
            ps.setBoolean(4, t.getIs_refunded() != null && t.getIs_refunded());
            ps.setInt(5, t.getPayment_id());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws Exception {
        String sql = "UPDATE hbs.M_D_PAYMENTS SET is_deleted=1, updated_at=GETDATE() WHERE payment_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean restore(int id) throws Exception {
        String sql = "UPDATE hbs.M_D_PAYMENTS SET is_deleted=0, updated_at=GETDATE() WHERE payment_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Transaction getById(int id) throws Exception {
        String sql = "SELECT * FROM hbs.M_D_PAYMENTS WHERE payment_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    @Override
    public List<Transaction> getAll() throws Exception {
        String sql = "SELECT * FROM hbs.M_D_PAYMENTS ORDER BY payment_id DESC";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public List<Transaction> getByBookingId(int bookingId) throws Exception {
        String sql = "SELECT * FROM hbs.M_D_PAYMENTS WHERE booking_id=? AND is_deleted=0";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Transaction map(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setPayment_id(rs.getInt("payment_id"));
        t.setBooking_id(rs.getInt("booking_id"));
        t.setPayment_mode(rs.getString("payment_mode"));
        t.setTransaction_id(rs.getString("transaction_id"));
        t.setAmount_paid(rs.getBigDecimal("amount_paid"));
        t.setPayment_status(rs.getString("payment_status"));
        t.setIs_refunded(rs.getBoolean("is_refunded"));
        t.setIs_deleted(rs.getBoolean("is_deleted"));
        t.setCreated_at(rs.getTimestamp("created_at"));
        t.setUpdated_at(rs.getTimestamp("updated_at"));
        return t;
    }
}
