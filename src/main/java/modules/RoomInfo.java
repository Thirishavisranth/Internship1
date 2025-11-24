package modules;
 
import java.math.BigDecimal;
 
public class RoomInfo {
    private int room_id;
    private int room_number;
    private String room_type;
    private BigDecimal price_per_day;
 
    public int getRoom_id() { return room_id; }
    public void setRoom_id(int room_id) { this.room_id = room_id; }
 
    public int getRoom_number() { return room_number; }
    public void setRoom_number(int room_number) { this.room_number = room_number; }
 
    public String getRoom_type() { return room_type; }
    public void setRoom_type(String room_type) { this.room_type = room_type; }
 
    public BigDecimal getPrice_per_day() { return price_per_day; }
    public void setPrice_per_day(BigDecimal price_per_day) { this.price_per_day = price_per_day; }
}