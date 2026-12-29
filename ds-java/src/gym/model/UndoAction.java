package gym.model;

/**
 * One step saved in the Undo stack.
 * ADD     -> undo deletes the member that was added
 * UPDATE  -> undo puts back the old values
 * DELETE  -> undo inserts the deleted member again with the same id
 * CHECKIN -> undo removes the attendance row
 */
public class UndoAction {
    public static final String ADD = "ADD";
    public static final String UPDATE = "UPDATE";
    public static final String DELETE = "DELETE";
    public static final String CHECKIN = "CHECKIN";

    public final String type;
    public final Member member;          // the member (old values for UPDATE / DELETE)
    public final Attendance attendance;  // only for CHECKIN
    public final String label;           // text shown on the screen

    public UndoAction(String type, Member member, Attendance attendance, String label) {
        this.type = type;
        this.member = member;
        this.attendance = attendance;
        this.label = label;
    }
}
