package modules;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {
    private Integer payment_id;
    private Integer booking_id;
    private String payment_mode;
    private String transaction_id;
    private BigDecimal amount_paid;
    private String payment_status;
    private Boolean is_refunded;
    private Boolean is_deleted;
    private Timestamp created_at;
    private Timestamp updated_at;

    public Integer getPayment_id() { return payment_id; }
    public void setPayment_id(Integer payment_id) { this.payment_id = payment_id; }

    public Integer getBooking_id() { return booking_id; }
    public void setBooking_id(Integer booking_id) { this.booking_id = booking_id; }

    public String getPayment_mode() { return payment_mode; }
    public void setPayment_mode(String payment_mode) { this.payment_mode = payment_mode; }

    public String getTransaction_id() { return transaction_id; }
    public void setTransaction_id(String transaction_id) { this.transaction_id = transaction_id; }

    public BigDecimal getAmount_paid() { return amount_paid; }
    public void setAmount_paid(BigDecimal amount_paid) { this.amount_paid = amount_paid; }

    public String getPayment_status() { return payment_status; }
    public void setPayment_status(String payment_status) { this.payment_status = payment_status; }

    public Boolean getIs_refunded() { return is_refunded; }
    public void setIs_refunded(Boolean is_refunded) { this.is_refunded = is_refunded; }

    public Boolean getIs_deleted() { return is_deleted; }
    public void setIs_deleted(Boolean is_deleted) { this.is_deleted = is_deleted; }

    public Timestamp getCreated_at() { return created_at; }
    public void setCreated_at(Timestamp created_at) { this.created_at = created_at; }

    public Timestamp getUpdated_at() { return updated_at; }
    public void setUpdated_at(Timestamp updated_at) { this.updated_at = updated_at; }
}
