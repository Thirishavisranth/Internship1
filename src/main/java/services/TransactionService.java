package services;

import java.util.List;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import dao.TransactionDaoImpl;
import modules.Transaction;

public class TransactionService {
    private static final Logger logger = LogManager.getLogger(TransactionService.class);
    private final TransactionDaoImpl dao = new TransactionDaoImpl();

    public int credit(Transaction t) throws Exception {
        logger.info("Service: credit for booking_id=" + t.getBooking_id());
        if (t.getAmount_paid() == null || t.getAmount_paid().doubleValue() <= 0) {
            throw new Exception("Invalid amount for credit transaction");
        }
        int id = dao.save(t);
        if (id == -1) throw new Exception("Failed to insert transaction record");
        return id;
    }

    public boolean update(Transaction t) throws Exception {
        logger.info("Service: update payment_id=" + t.getPayment_id());
        return dao.update(t);
    }

    public boolean delete(int id) throws Exception { return dao.delete(id); }

    public boolean restore(int id) throws Exception { return dao.restore(id); }

    public List<Transaction> getAll() throws Exception { return dao.getAll(); }

    public Transaction getById(int id) throws Exception { return dao.getById(id); }

    public List<Transaction> getByBookingId(int bookingId) throws Exception { return dao.getByBookingId(bookingId); }
}
