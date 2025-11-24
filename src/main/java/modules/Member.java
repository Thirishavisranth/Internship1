package modules;

public class Member {
    private int member_id;      
    private int booking_id;
    private String full_name;
    private int age;

    public int getMember_id() { return member_id; }
    public void setMember_id(int member_id) { this.member_id = member_id; }

    public int getBooking_id() { return booking_id; }
    public void setBooking_id(int booking_id) { this.booking_id = booking_id; }

    public String getFull_name() { return full_name; }
    public void setFull_name(String full_name) { this.full_name = full_name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
}
