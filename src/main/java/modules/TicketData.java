// modules/TicketData.java
package modules;
import java.sql.Date;
import java.util.List;

public class TicketData {
    public int booking_id;
    public String hotel_name;
    public String location;
    public Date check_in_date;
    public Date check_out_date;
    public double total_amount;
    public String status;
    public String room_type;     
    public String room_number;   

    // payment
    public String payment_mode;
    public String transaction_id;
    public String payment_status;

    public int total_members;
    public List<Member> members;

    public static class Member {
        public String full_name;
        public Integer age;
        public Member(String n,Integer a){ full_name=n; age=a; }
    }
}
