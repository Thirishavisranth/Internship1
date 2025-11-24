package modules;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Refund {
	private Integer refund_id;
	private Integer payment_id;
    private Integer booking_id;
    private BigDecimal refund_amount;
    private Timestamp refund_date;
    private Boolean is_deleted;
    private Timestamp updated_at;
    
	public Timestamp getUpdated_at() {
		return updated_at;
	}
	public void setUpdated_at(Timestamp updated_at) {
		this.updated_at = updated_at;
	}
	public Integer getRefund_id() {
		return refund_id;
	}
	public void setRefund_id(Integer refund_id) {
		this.refund_id = refund_id;
	}
	public Integer getPayment_id() {
		return payment_id;
	}
	public void setPayment_id(Integer payment_id) {
		this.payment_id = payment_id;
	}
	public Integer getBooking_id() {
		return booking_id;
	}
	public void setBooking_id(Integer booking_id) {
		this.booking_id = booking_id;
	}
	public BigDecimal getRefund_amount() {
		return refund_amount;
	}
	public void setRefund_amount(BigDecimal refund_amount) {
		this.refund_amount = refund_amount;
	}
	public Timestamp getRefund_date() {
		return refund_date;
	}
	public void setRefund_date(Timestamp refund_date) {
		this.refund_date = refund_date;
	}
	public Boolean getIs_deleted() {
		return is_deleted;
	}
	public void setIs_deleted(Boolean is_deleted) {
		this.is_deleted = is_deleted;
	}
	

}
