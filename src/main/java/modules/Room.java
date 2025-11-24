package modules;

public class Room {
    
	
	private Integer room_id;
    private Integer hotel_id;
    private Integer room_number;
    private Integer floor_number;
    private String room_type;
    private java.math.BigDecimal price_per_day;
    private String availability_status;
    private Boolean is_deleted;
    private java.sql.Timestamp created_at;
    private java.sql.Timestamp updated_at;
    private String hotel_name;
    private Integer capacity;
    
    
    
//    "select r.room_id,r.hotel_id,h.hotel_name,r.room_number,r.floor_number,r.room_type,r.price_per_day,\r\n"
//	+ "r.availability_status,r.is_deleted,r.created_at,r.updated_at,r.capacity\r\n"
//	+ "from hbs.M_D_ROOMS r\r\n"
//	+ "join hbs.M_D_HOTELS h\r\n"
//	+ "on h.hotel_id=r.hotel_id\r\n"
//	+ "ORDER BY r.room_id DESC";

    // Getters and setters
    public Integer getRoom_id() { return room_id; }
    public void setRoom_id(Integer room_id) { this.room_id = room_id; }

    public Integer getHotel_id() { return hotel_id; }
    public void setHotel_id(Integer hotel_id) { this.hotel_id = hotel_id; }

    public Integer getRoom_number() { return room_number; }
    public void setRoom_number(Integer room_number) { this.room_number = room_number; }

    public Integer getFloor_number() { return floor_number; }
    public void setFloor_number(Integer floor_number) { this.floor_number = floor_number; }

    public String getRoom_type() { return room_type; }
    public void setRoom_type(String room_type) { this.room_type = room_type; }

    public java.math.BigDecimal getPrice_per_day() { return price_per_day; }
    public void setPrice_per_day(java.math.BigDecimal price_per_day) { this.price_per_day = price_per_day; }

    public String getAvailability_status() { return availability_status; }
    public void setAvailability_status(String availability_status) { this.availability_status = availability_status; }

    public Boolean getIs_deleted() { return is_deleted; }
    public void setIs_deleted(Boolean is_deleted) { this.is_deleted = is_deleted; }

    public java.sql.Timestamp getCreated_at() { return created_at; }
    public void setCreated_at(java.sql.Timestamp created_at) { this.created_at = created_at; }

    public java.sql.Timestamp getUpdated_at() { return updated_at; }
    public void setUpdated_at(java.sql.Timestamp updated_at) { this.updated_at = updated_at; }
    public String getHotel_name() {
		return hotel_name;
	}
	public void setHotel_name(String hotel_name) {
		this.hotel_name = hotel_name;
	}
	public Integer getCapacity() {
		return capacity;
	}
	public void setCapacity(Integer capacity) {
		this.capacity = capacity;
	}
}
