package gym.model;

/** One check-in today (row in the "attendance" table). */
public class Attendance {
    public int id;
    public int memberId;
    public String memberName;
    public String time;

    public Attendance(int id, int memberId, String memberName, String time) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.time = time;
    }
}
