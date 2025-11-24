package dao;

import java.util.List;

import modules.Refund;

public interface RefundDao {
	List<Refund> getAll() throws Exception;
	boolean delete(int id) throws Exception; 

}