package modules;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class Booking {
    public String getHotel_name() {
		return hotel_name;
	}
	public void setHotel_name(String hotel_name) {
		this.hotel_name = hotel_name;
	}
	public Integer getFloor_number() {
		return floor_number;
	}
	public void setFloor_number(Integer floor_number) {
		this.floor_number = floor_number;
	}
	public String getRoom_type() {
		return room_type;
	}
	public void setRoom_type(String room_type) {
		this.room_type = room_type;
	}
	public Integer getRoom_number() {
		return room_number;
	}
	public void setRoom_number(Integer room_number) {
		this.room_number = room_number;
	}
	public String getFull_name() {
		return full_name;
	}
	public void setFull_name(String full_name) {
		this.full_name = full_name;
	}
	private Integer booking_id;
    private Integer user_id;
    private Integer hotel_id;
    private Integer room_id;
    private Integer payment_id;
    private Date check_in_date;
    private Date check_out_date;
    private Integer total_members;
    private BigDecimal total_amount;
    private String status;  
    private Integer ratings;
    private Boolean is_deleted;
    private Timestamp created_at;
    private Timestamp updated_at;
    private String full_name;
    private String hotel_name;
    private Integer floor_number;
    private String room_type;
    private Integer room_number;

    // Getters & Setters
    public Integer getBooking_id() { return booking_id; }
    public void setBooking_id(Integer booking_id) { this.booking_id = booking_id; }

    public Integer getUser_id() { return user_id; }
    public void setUser_id(Integer user_id) { this.user_id = user_id; }

    public Integer getHotel_id() { return hotel_id; }
    public void setHotel_id(Integer hotel_id) { this.hotel_id = hotel_id; }

    public Integer getRoom_id() { return room_id; }
    public void setRoom_id(Integer room_id) { this.room_id = room_id; }

    public Integer getPayment_id() { return payment_id; }
    public void setPayment_id(Integer payment_id) { this.payment_id = payment_id; }

    public Date getCheck_in_date() { return check_in_date; }
    public void setCheck_in_date(Date check_in_date) { this.check_in_date = check_in_date; }

    public Date getCheck_out_date() { return check_out_date; }
    public void setCheck_out_date(Date check_out_date) { this.check_out_date = check_out_date; }

    public Integer getTotal_members() { return total_members; }
    public void setTotal_members(Integer total_members) { this.total_members = total_members; }

    public BigDecimal getTotal_amount() { return total_amount; }
    public void setTotal_amount(BigDecimal total_amount) { this.total_amount = total_amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getRatings() { return ratings; }
    public void setRatings(Integer ratings) { this.ratings = ratings; }

    public Boolean getIs_deleted() { return is_deleted; }
    public void setIs_deleted(Boolean is_deleted) { this.is_deleted = is_deleted; }

    public Timestamp getCreated_at() { return created_at; }
    public void setCreated_at(Timestamp created_at) { this.created_at = created_at; }

    public Timestamp getUpdated_at() { return updated_at; }
    public void setUpdated_at(Timestamp updated_at) { this.updated_at = updated_at; }
}
