package modules;

public class AvailableRoomResult {
    private int hotel_id;
    private String hotel_name;
    private String location;
    private String room_type;
    private int available_count;
    private String image_src;

    public int getHotel_id() { return hotel_id; }
    public void setHotel_id(int hotel_id) { this.hotel_id = hotel_id; }

    public String getHotel_name() { return hotel_name; }
    public void setHotel_name(String hotel_name) { this.hotel_name = hotel_name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getRoom_type() { return room_type; }
    public void setRoom_type(String room_type) { this.room_type = room_type; }

    public int getAvailable_count() { return available_count; }
    public void setAvailable_count(int available_count) { this.available_count = available_count; }

    public String getImage_src() { return image_src; }
    public void setImage_src(String image_src) { this.image_src = image_src; }
}
