package gym.model;

/** One line in the activity log. */
public class LogEntry {
    public final String time;
    public final String text;

    public LogEntry(String time, String text) {
        this.time = time;
        this.text = text;
    }
}
