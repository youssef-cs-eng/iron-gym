package gym.model;

/** One gym member = one row in the "registrations" table. */
public class Member {
    public int id;
    public String fullName;
    public String phone;
    public String email;     // may be empty
    public String plan;
    public String goal;
    public String message;   // may be empty
    public String createdAt;

    // Not columns of "registrations" - only used by the review Queue:
    public boolean reviewed;  // true when the admin already called this member (row in member_reviews)
    public boolean queued;    // true while the member is inside the review queue

    public Member(int id, String fullName, String phone, String email,
                  String plan, String goal, String message, String createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email == null ? "" : email;
        this.plan = plan;
        this.goal = goal;
        this.message = message == null ? "" : message;
        this.createdAt = createdAt == null ? "" : createdAt;
    }

    /** A separate copy (used by Undo so the old values are not changed). */
    public Member copy() {
        Member m = new Member(id, fullName, phone, email, plan, goal, message, createdAt);
        m.reviewed = reviewed;
        return m;
    }
}
