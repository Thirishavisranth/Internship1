package modules;

import java.math.BigDecimal;

public class ManagerRoom {
    private Integer room_id;        
    private Integer hotel_id;       
    private Integer manager_id;     
    private Integer room_number;    
    private Integer floor_number;   
    private String  room_type;      
    private BigDecimal price_per_day; 
    private Integer capacity;       
    private String availability_status;
    public Integer getRoom_id() { return room_id; }
    public void setRoom_id(Integer room_id) { this.room_id = room_id; }
    public Integer getHotel_id() { return hotel_id; }
    public void setHotel_id(Integer hotel_id) { this.hotel_id = hotel_id; }
    public Integer getManager_id() { return manager_id; }
    public void setManager_id(Integer manager_id) { this.manager_id = manager_id; }
    public Integer getRoom_number() { return room_number; }
    public void setRoom_number(Integer room_number) { this.room_number = room_number; }
    public Integer getFloor_number() { return floor_number; }
    public void setFloor_number(Integer floor_number) { this.floor_number = floor_number; }
    public String getRoom_type() { return room_type; }
    public void setRoom_type(String room_type) { this.room_type = room_type; }
    public BigDecimal getPrice_per_day() { return price_per_day; }
    public void setPrice_per_day(BigDecimal price_per_day) { this.price_per_day = price_per_day; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
	public String getAvailability_status() {
		return availability_status;
	}
	public void setAvailability_status(String availability_status) {
		this.availability_status = availability_status;
	}
}
