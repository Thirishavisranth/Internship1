package modules;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class PaymentForm {
    private int booking_id;
    private String payment_mode;
    private BigDecimal amount_paid;
    private String transaction_id;

    public int getBooking_id() { return booking_id; }
    public void setBooking_id(int booking_id) { this.booking_id = booking_id; }

    public String getPayment_mode() { return payment_mode; }
    public void setPayment_mode(String payment_mode) { this.payment_mode = payment_mode; }

    public BigDecimal getAmount_paid() { return amount_paid; }
    public void setAmount_paid(BigDecimal amount_paid) { this.amount_paid = amount_paid; }

    public String getTransaction_id() { return transaction_id; }
    public void setTransaction_id(String transaction_id) { this.transaction_id = transaction_id; }
}
