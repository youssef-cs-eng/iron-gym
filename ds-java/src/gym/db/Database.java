package gym.db;

import gym.ds.SinglyLinkedListTail;
import gym.model.Attendance;
import gym.model.Member;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The link between the data structures and MySQL (the SAME database the website uses).
 * It reads the connection settings from iron_gym/config.php, so the website and
 * the Java program always talk to the same database "iron_gym".
 *
 * Every result is returned inside OUR OWN SinglyLinkedListTail (no ArrayList).
 */
public class Database {

    private final String url;
    private final String user;
    private final String pass;
    private Connection connection;

    public Database(String host, String dbName, String user, String pass) {
        this.url = "jdbc:mariadb://" + host + ":3306/" + dbName
                + "?useUnicode=true&characterEncoding=utf8&connectTimeout=4000";
        this.user = user;
        this.pass = pass;
    }

    /** Read db_host, db_name, db_user, db_pass from the website's config.php. */
    public static Database fromConfigPhp(Path configPhp) throws Exception {
        String text = new String(Files.readAllBytes(configPhp), StandardCharsets.UTF_8);
        return new Database(read(text, "db_host", "127.0.0.1"), read(text, "db_name", "iron_gym"),
                read(text, "db_user", "root"), read(text, "db_pass", ""));
    }

    private static String read(String php, String key, String fallback) {
        Matcher m = Pattern.compile("'" + key + "'\\s*=>\\s*'([^']*)'").matcher(php);
        return m.find() ? m.group(1) : fallback;
    }

    public String describe() { return url.substring(0, url.indexOf('?')) + " (user: " + user + ")"; }

    private Connection conn() throws SQLException {
        if (connection == null || !connection.isValid(2)) {
            connection = DriverManager.getConnection(url, user, pass);
        }
        return connection;
    }

    /** The website already has "registrations". We add 2 small tables for the queue and attendance. */
    public void ensureTables() throws SQLException {
        try (Statement st = conn().createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS member_reviews ("
                    + " registration_id INT UNSIGNED PRIMARY KEY,"
                    + " reviewed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + " FOREIGN KEY (registration_id) REFERENCES registrations(id) ON DELETE CASCADE"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");
            st.execute("CREATE TABLE IF NOT EXISTS attendance ("
                    + " id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,"
                    + " registration_id INT UNSIGNED NOT NULL,"
                    + " check_in TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + " INDEX idx_check_in (check_in),"
                    + " FOREIGN KEY (registration_id) REFERENCES registrations(id) ON DELETE CASCADE"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");
        }
    }

    private static final String MEMBER_COLUMNS =
            "id, full_name, phone, email, plan, goal, message, DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created,"
            + " (SELECT COUNT(*) FROM member_reviews v WHERE v.registration_id = registrations.id) AS reviewed";

    private static Member toMember(ResultSet rs) throws SQLException {
        Member m = new Member(rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"),
                rs.getString("email"), rs.getString("plan"), rs.getString("goal"),
                rs.getString("message"), rs.getString("created"));
        m.reviewed = rs.getInt("reviewed") > 0;
        return m;
    }

    /** Number of rows + biggest id: used to notice changes made by the website admin panel. */
    public int[] countAndMaxId() throws SQLException {
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*), COALESCE(MAX(id), 0) FROM registrations")) {
            rs.next();
            return new int[] { rs.getInt(1), rs.getInt(2) };
        }
    }

    /** All members with id > afterId, oldest first (afterId = 0 loads everything). */
    public SinglyLinkedListTail<Member> loadMembersAfter(int afterId) throws SQLException {
        SinglyLinkedListTail<Member> list = new SinglyLinkedListTail<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT " + MEMBER_COLUMNS + " FROM registrations WHERE id > ? ORDER BY id ASC")) {
            ps.setInt(1, afterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.addLast(toMember(rs));
            }
        }
        return list;
    }

    /** Insert a new member, returns the new id and creation time. */
    public Member insertMember(Member m) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "INSERT INTO registrations (full_name, phone, email, plan, goal, message) VALUES (?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, m);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) m.id = keys.getInt(1);
            }
        }
        m.createdAt = readCreatedAt(m.id);
        return m;
    }

    /** Used by Undo of a delete: put the member back with the SAME id and date. */
    public void restoreMember(Member m) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "INSERT INTO registrations (id, full_name, phone, email, plan, goal, message, created_at)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, m.id);
            ps.setString(2, m.fullName);
            ps.setString(3, m.phone);
            ps.setString(4, m.email.isEmpty() ? null : m.email);
            ps.setString(5, m.plan);
            ps.setString(6, m.goal);
            ps.setString(7, m.message.isEmpty() ? null : m.message);
            ps.setString(8, m.createdAt);
            ps.executeUpdate();
        }
    }

    public void updateMember(Member m) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE registrations SET full_name=?, phone=?, email=?, plan=?, goal=?, message=? WHERE id=?")) {
            fill(ps, m);
            ps.setInt(7, m.id);
            ps.executeUpdate();
        }
    }

    public void deleteMember(int id) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM registrations WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static void fill(PreparedStatement ps, Member m) throws SQLException {
        ps.setString(1, m.fullName);
        ps.setString(2, m.phone);
        ps.setString(3, m.email.isEmpty() ? null : m.email);
        ps.setString(4, m.plan);
        ps.setString(5, m.goal);
        ps.setString(6, m.message.isEmpty() ? null : m.message);
    }

    private String readCreatedAt(int id) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') FROM registrations WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : ""; }
        }
    }

    /** Is this registration already reviewed (called) by the admin? */
    public boolean isReviewed(int registrationId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT 1 FROM member_reviews WHERE registration_id=?")) {
            ps.setInt(1, registrationId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void markReviewed(int registrationId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "INSERT IGNORE INTO member_reviews (registration_id) VALUES (?)")) {
            ps.setInt(1, registrationId);
            ps.executeUpdate();
        }
    }

    /** Today's check-ins, oldest first. */
    public SinglyLinkedListTail<Attendance> loadTodayAttendance() throws SQLException {
        SinglyLinkedListTail<Attendance> list = new SinglyLinkedListTail<>();
        String sql = "SELECT a.id, a.registration_id, r.full_name, DATE_FORMAT(a.check_in, '%h:%i %p') AS t"
                + " FROM attendance a JOIN registrations r ON r.id = a.registration_id"
                + " WHERE DATE(a.check_in) = CURDATE() ORDER BY a.check_in ASC, a.id ASC";
        try (Statement st = conn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.addLast(new Attendance(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4)));
            }
        }
        return list;
    }

    public Attendance insertCheckIn(Member m) throws SQLException {
        int newId = 0;
        try (PreparedStatement ps = conn().prepareStatement(
                "INSERT INTO attendance (registration_id) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.id);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) newId = keys.getInt(1); }
        }
        String time = "";
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT DATE_FORMAT(check_in, '%h:%i %p') FROM attendance WHERE id=?")) {
            ps.setInt(1, newId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) time = rs.getString(1); }
        }
        return new Attendance(newId, m.id, m.fullName, time);
    }

    public void deleteAttendance(int attendanceId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM attendance WHERE id=?")) {
            ps.setInt(1, attendanceId);
            ps.executeUpdate();
        }
    }
}
