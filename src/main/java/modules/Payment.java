package modules;

import java.util.Date;

public class Payment {
    private int payment_id;
    private Integer booking_id;       
    private String payment_mode;       
    private String transaction_id;
    private double amount_paid;
    private String payment_status;     
    private Date payment_date;

    public int getPayment_id() { return payment_id; }
    public void setPayment_id(int payment_id) { this.payment_id = payment_id; }

    public Integer getBooking_id() { return booking_id; }
    public void setBooking_id(Integer booking_id) { this.booking_id = booking_id; }

    public String getPayment_mode() { return payment_mode; }
    public void setPayment_mode(String payment_mode) { this.payment_mode = payment_mode; }

    public String getTransaction_id() { return transaction_id; }
    public void setTransaction_id(String transaction_id) { this.transaction_id = transaction_id; }

    public double getAmount_paid() { return amount_paid; }
    public void setAmount_paid(double amount_paid) { this.amount_paid = amount_paid; }

    public String getPayment_status() { return payment_status; }
    public void setPayment_status(String payment_status) { this.payment_status = payment_status; }

    public Date getPayment_date() { return payment_date; }
    public void setPayment_date(Date payment_date) { this.payment_date = payment_date; }
}
