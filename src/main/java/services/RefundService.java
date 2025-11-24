package services;

import java.util.List;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import dao.RefundDaoImpl;
import modules.Refund;

public class RefundService {


  private static final Logger logger = LogManager.getLogger(RefundService.class);
  private final RefundDaoImpl dao = new RefundDaoImpl();
  
  public List<Refund> getAll() throws Exception { return dao.getAll(); }
  public boolean delete(int id) throws Exception { return dao.delete(id); }


}
