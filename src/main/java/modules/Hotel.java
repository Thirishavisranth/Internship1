	package modules;
	
	import java.util.UUID;
	
	public class Hotel {
	   
		private Integer hotel_id;
	    private String hotel_name;
	    private Integer no_of_floors;
	    private String room_types; 
	    private Integer no_of_rooms;
	    private Double ratings;
	    private String location;
	    private String email;
	    private String phone_num;
	
	    private UUID image_id;
	    private byte[] image_data;
	    private String image_hash;
	    
	    private Boolean is_deleted;
	    private java.sql.Timestamp created_at;
	    private java.sql.Timestamp updated_at;
	  
	
	    public Boolean getIs_deleted() { return is_deleted; }
	    public void setIs_deleted(Boolean is_deleted) { this.is_deleted = is_deleted; }
	
	    public java.sql.Timestamp getCreated_at() { return created_at; }
	    public void setCreated_at(java.sql.Timestamp created_at) { this.created_at = created_at; }
	
	    public java.sql.Timestamp getUpdated_at() { return updated_at; }
	    public void setUpdated_at(java.sql.Timestamp updated_at) { this.updated_at = updated_at; }
	    // getters & setters
	    public Integer getHotel_id() { return hotel_id; }
	    public void setHotel_id(Integer hotel_id) { this.hotel_id = hotel_id; }
	
	    public String getHotel_name() { return hotel_name; }
	    public void setHotel_name(String hotel_name) { this.hotel_name = hotel_name; }
	
	    public Integer getNo_of_floors() { return no_of_floors; }
	    public void setNo_of_floors(Integer no_of_floors) { this.no_of_floors = no_of_floors; }
	
	    public String getRoom_types() { return room_types; }
	    public void setRoom_types(String room_types) { this.room_types = room_types; }
	    
	    public Integer getNo_of_rooms() {
			return no_of_rooms;
		}
		public void setNo_of_rooms(Integer no_of_rooms) {
			this.no_of_rooms = no_of_rooms;
		}
	
	    public Double getRatings() { return ratings; }
	    public void setRatings(Double ratings) { this.ratings = ratings; }
	
	    public String getLocation() { return location; }
	    public void setLocation(String location) { this.location = location; }
	
	    public String getEmail() { return email; }
	    public void setEmail(String email) { this.email = email; }
	
	    public String getPhone_num() { return phone_num; }
	    public void setPhone_num(String phone_num) { this.phone_num = phone_num; }
	
	    public UUID getImage_id() { return image_id; }
	    public void setImage_id(UUID image_id) { this.image_id = image_id; }
	
	    public byte[] getImage_data() { return image_data; }
	    public void setImage_data(byte[] image_data) { this.image_data = image_data; }
	
	    public String getImage_hash() { return image_hash; }
	    public void setImage_hash(String image_hash) { this.image_hash = image_hash; }
	}
