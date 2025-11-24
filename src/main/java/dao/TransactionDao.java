package dao;

import java.util.List;
import modules.Transaction;

public interface TransactionDao {
    int save(Transaction t) throws Exception;                 
    boolean update(Transaction t) throws Exception;
    boolean delete(int id) throws Exception;                  
    boolean restore(int id) throws Exception;
    Transaction getById(int id) throws Exception;
    List<Transaction> getAll() throws Exception;
    List<Transaction> getByBookingId(int bookingId) throws Exception;
}
