package modules;

import java.sql.Date;
import java.util.List;

public class BookingForm {
    private int user_id;
    private int hotel_id;
    private int room_id;
    private String check_in_date;
    private String check_out_date;
    private int total_members;
    private double total_amount;
    private String status;

    private String payment_mode;
    private String transaction_id;
    private String payment_status;

    private String image_src;
    
    private List<TicketData.Member> members;

    public List<TicketData.Member> getMembers() {
		return members;
	}
	public void setMembers(List<TicketData.Member> members) {
		this.members = members;
	}
	// Getters & Setters
    public int getUser_id() { return user_id; }
    public void setUser_id(int user_id) { this.user_id = user_id; }
    public int getHotel_id() { return hotel_id; }
    public void setHotel_id(int hotel_id) { this.hotel_id = hotel_id; }
    public int getRoom_id() { return room_id; }
    public void setRoom_id(int room_id) { this.room_id = room_id; }
    public String getCheck_in_date() { return check_in_date; }
    public void setCheck_in_date(String check_in_date) { this.check_in_date = check_in_date; }
    public String getCheck_out_date() { return check_out_date; }
    public void setCheck_out_date(String check_out_date) { this.check_out_date = check_out_date; }
    public int getTotal_members() { return total_members; }
    public void setTotal_members(int total_members) { this.total_members = total_members; }
    public double getTotal_amount() { return total_amount; }
    public void setTotal_amount(double total_amount) { this.total_amount = total_amount; }
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getPayment_mode() {
		return payment_mode;
	}
	public void setPayment_mode(String payment_mode) {
		this.payment_mode = payment_mode;
	}
	public String getTransaction_id() {
		return transaction_id;
	}
	public void setTransaction_id(String transaction_id) {
		this.transaction_id = transaction_id;
	}
	public String getPayment_status() {
		return payment_status;
	}
	public void setPayment_status(String payment_status) {
		this.payment_status = payment_status;
	}
	public String getImage_src() {
		return image_src;
	}
	public void setImage_src(String image_src) {
		this.image_src = image_src;
	}
    
}
