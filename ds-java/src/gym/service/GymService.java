package gym.service;

import gym.db.Database;
import gym.ds.ArrayStack;
import gym.ds.CircularArrayQueue;
import gym.ds.DoublyLinkedList;
import gym.ds.DoublyLinkedListTail;
import gym.ds.FixedArray;
import gym.ds.LinkedQueue;
import gym.ds.LinkedStack;
import gym.ds.MyQueue;
import gym.ds.MyStack;
import gym.ds.SinglyLinkedList;
import gym.ds.SinglyLinkedListTail;
import gym.ds.StructureException;
import gym.model.Attendance;
import gym.model.LogEntry;
import gym.model.Member;
import gym.model.Plan;
import gym.model.UndoAction;

import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

/**
 * The brain of the project: every operation goes through here.
 * It keeps the data structures and the database in sync:
 *
 *   members      SinglyLinkedListTail  -> registration order (append new rows from the website)
 *   sorted       DoublyLinkedListTail  -> Sorted Insert by name, A->Z from head, Z->A from tail
 *   log          SinglyLinkedList      -> newest operation first (addFirst)
 *   attendance   DoublyLinkedList      -> today's check-ins, Previous / Next navigation
 *   undo         MyStack               -> ArrayStack (10 steps) OR LinkedStack (unlimited)
 *   reviewQueue  MyQueue               -> CircularArrayQueue (capacity 8) OR LinkedQueue
 *   plans        FixedArray            -> the 4 plans with prices (index access O(1))
 */
public class GymService {

    public static final int UNDO_ARRAY_CAPACITY = 10;
    public static final int QUEUE_ARRAY_CAPACITY = 8;
    private static final int LOG_MAX = 40;

    private final Database db;            // null = offline demo mode (no MySQL)
    private String dbStatus;

    private final SinglyLinkedListTail<Member> members = new SinglyLinkedListTail<>();
    private final DoublyLinkedListTail<Member> sorted = new DoublyLinkedListTail<>();
    private final SinglyLinkedList<LogEntry> log = new SinglyLinkedList<>();
    private final DoublyLinkedList<Attendance> attendance = new DoublyLinkedList<>();
    private DoublyLinkedList.Node<Attendance> attendanceCursor;
    private MyStack<UndoAction> undo = new ArrayStack<>(UNDO_ARRAY_CAPACITY);
    private MyQueue<Member> reviewQueue = new CircularArrayQueue<>(QUEUE_ARRAY_CAPACITY);
    private final FixedArray<Plan> plans = new FixedArray<>(4);
    private final FixedArray<String> goals = new FixedArray<>(4);

    private int maxId = 0;           // biggest id we already loaded
    private int offlineNextId = 1;   // only used without a database
    private int waitingOutsideQueue = 0;

    /** Name order for the sorted list (ties broken by id so the order is stable). */
    public static final Comparator<Member> BY_NAME = new Comparator<Member>() {
        public int compare(Member a, Member b) {
            int c = a.fullName.compareToIgnoreCase(b.fullName);
            return c != 0 ? c : Integer.compare(a.id, b.id);
        }
    };
    public static final Comparator<Member> BY_ID = new Comparator<Member>() {
        public int compare(Member a, Member b) { return Integer.compare(a.id, b.id); }
    };

    public GymService(Database db, String dbStatus) {
        this.db = db;
        this.dbStatus = dbStatus;
        // Same plans and prices as pricing.html / contact.html
        plans.set(0, new Plan("الباقة الشهرية", 500));
        plans.set(1, new Plan("باقة 3 شهور", 1300));
        plans.set(2, new Plan("باقة 6 شهور", 2400));
        plans.set(3, new Plan("الباقة السنوية", 4500));
        goals.set(0, "بناء العضلات");
        goals.set(1, "حرق الدهون");
        goals.set(2, "رفع اللياقة");
        goals.set(3, "تأهيل ومرونة");
    }

    // ------------------------------------------------------------------ getters for the screen
    public boolean isOnline() { return db != null; }
    public String dbStatus() { return dbStatus; }
    public SinglyLinkedListTail<Member> members() { return members; }
    public DoublyLinkedListTail<Member> sorted() { return sorted; }
    public SinglyLinkedList<LogEntry> log() { return log; }
    public DoublyLinkedList<Attendance> attendance() { return attendance; }
    public DoublyLinkedList.Node<Attendance> attendanceCursor() { return attendanceCursor; }
    public MyStack<UndoAction> undo() { return undo; }
    public MyQueue<Member> reviewQueue() { return reviewQueue; }
    public FixedArray<Plan> plans() { return plans; }
    public FixedArray<String> goals() { return goals; }
    public int waitingOutsideQueue() { return waitingOutsideQueue; }

    /** How many members chose each plan - result is an array of 4 counters (index = plan index). */
    public synchronized FixedArray<Integer> planCounts() {
        final FixedArray<Integer> counts = new FixedArray<>(plans.length());
        for (int i = 0; i < counts.length(); i++) counts.set(i, 0);
        members.forEach(m -> {
            int i = planIndex(m.plan);
            if (i >= 0) counts.set(i, counts.get(i) + 1);
        });
        return counts;
    }

    private int planIndex(final String name) {
        return plans.indexOf(p -> p.name.equals(name));
    }

    // ------------------------------------------------------------------ loading / sync with MySQL

    /** Load everything from the database into the structures (or demo data when offline). */
    public synchronized void fullReload() {
        if (db == null && offlineNextId > 1) return;   // offline: nothing to reload from
        members.clear();
        sorted.clear();
        attendance.clear();
        attendanceCursor = null;
        reviewQueue = reviewQueue instanceof CircularArrayQueue
                ? new CircularArrayQueue<Member>(QUEUE_ARRAY_CAPACITY) : new LinkedQueue<Member>();
        maxId = 0;
        if (db == null) { loadDemoData(); return; }
        try {
            SinglyLinkedListTail<Member> rows = db.loadMembersAfter(0);
            rows.forEach(this::addLoadedMember);
            SinglyLinkedListTail<Attendance> today = db.loadTodayAttendance();
            today.forEach(a -> attendance.addFirst(a));          // newest check-in ends at the head
            attendanceCursor = attendance.getHead();
            refillQueue();
            addLog("تم تحميل " + members.size() + " عضو من قاعدة البيانات");
        } catch (Exception e) {
            dbStatus = "خطأ في قاعدة البيانات: " + e.getMessage();
            addLog(dbStatus);
        }
    }

    private void addLoadedMember(Member m) {
        members.addLast(m);                 // O(1) because the list has a tail
        sorted.sortedInsert(m, BY_NAME);    // O(n) sorted insert
        if (m.id > maxId) maxId = m.id;
    }

    /**
     * Called every few seconds by the dashboard.
     * New registrations from the website form (contact.html -> api/register.php -> MySQL)
     * are appended to the tail and enter the review queue.
     * If the admin panel deleted rows, we reload everything.
     */
    public synchronized void syncFromDatabase() {
        if (db == null) return;
        try {
            int[] info = db.countAndMaxId();
            int expectedCount = members.size();
            if (info[1] > maxId) {
                SinglyLinkedListTail<Member> fresh = db.loadMembersAfter(maxId);
                expectedCount += fresh.size();
                fresh.forEach(m -> {
                    addLoadedMember(m);
                    addLog("طلب جديد من الموقع: " + m.fullName + " (#" + m.id + ")");
                });
                refillQueue();
            }
            if (info[0] != expectedCount) {
                addLog("في تغيير حصل من لوحة إدارة الموقع - إعادة تحميل");
                fullReload();
            }
            dbStatus = "متصل: " + db.describe();
        } catch (Exception e) {
            dbStatus = "خطأ في قاعدة البيانات: " + e.getMessage();
        }
    }

    // ------------------------------------------------------------------ CRUD

    /** Same validation rules as the website's api/register.php */
    private String validate(Member m, int ignoreId) {
        if (m.fullName.isEmpty() || m.fullName.length() > 150) return "الاسم مطلوب (حد أقصى 150 حرف)";
        if (!m.phone.matches("^[0-9+()\\s.-]{7,30}$")) return "رقم الهاتف غير صحيح (7 إلى 30 رقم)";
        if (!m.email.isEmpty() && (!m.email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || m.email.length() > 190))
            return "البريد الإلكتروني غير صحيح";
        if (planIndex(m.plan) < 0) return "اختار باقة من الباقات الأربعة";
        if (goals.indexOf(g -> g.equals(m.goal)) < 0) return "اختار هدف من القائمة";
        if (m.message.length() > 3000) return "الملاحظات طويلة جداً";
        final String phone = digits(m.phone);
        Member same = members.find(x -> x.id != ignoreId && digits(x.phone).equals(phone));   // Linear Search
        if (same != null) return "رقم الهاتف ده مسجل قبل كده للعضو: " + same.fullName + " (#" + same.id + ")";
        return null;
    }

    private static String digits(String s) { return s.replaceAll("[^0-9]", ""); }

    public synchronized Result addMember(Member m) {
        String error = validate(m, -1);
        if (error != null) return Result.fail(error);
        try {
            if (db != null) db.insertMember(m);
            else { m.id = offlineNextId++; m.createdAt = now("yyyy-MM-dd HH:mm:ss"); }
        } catch (Exception e) { return Result.fail("الداتابيز رفضت الإضافة: " + e.getMessage()); }
        addLoadedMember(m);
        m.reviewed = true;   // added by the admin himself, no need to review
        if (db != null) try { db.markReviewed(m.id); } catch (Exception ignored) { }
        String warn = pushUndo(new UndoAction(UndoAction.ADD, m.copy(), null, "إضافة " + m.fullName));
        addLog("إضافة عضو: " + m.fullName + " (#" + m.id + ")");
        return Result.ok("تمت إضافة " + m.fullName + " برقم #" + m.id + warn);
    }

    public synchronized Result updateMember(Member changed) {
        final int id = changed.id;
        Member current = members.find(x -> x.id == id);
        if (current == null) return Result.fail("العضو #" + id + " مش موجود");
        String error = validate(changed, id);
        if (error != null) return Result.fail(error);
        Member old = current.copy();
        try { if (db != null) db.updateMember(changed); }
        catch (Exception e) { return Result.fail("الداتابيز رفضت التعديل: " + e.getMessage()); }
        applyValues(current, changed);
        String warn = pushUndo(new UndoAction(UndoAction.UPDATE, old, null, "تعديل " + old.fullName));
        addLog("تعديل بيانات: " + current.fullName + " (#" + id + ")");
        return Result.ok("تم حفظ التعديل" + warn);
    }

    /** Copy the new values into the same object, then fix its place in the sorted list. */
    private void applyValues(final Member target, Member values) {
        sorted.remove(x -> x == target);
        target.fullName = values.fullName;
        target.phone = values.phone;
        target.email = values.email;
        target.plan = values.plan;
        target.goal = values.goal;
        target.message = values.message;
        sorted.sortedInsert(target, BY_NAME);
        // the attendance list shows the name too
        attendance.forEach(a -> { if (a.memberId == target.id) a.memberName = target.fullName; });
    }

    public synchronized Result deleteMember(final int id) {
        Member current = members.find(x -> x.id == id);
        if (current == null) return Result.fail("العضو #" + id + " مش موجود");
        try { if (db != null) db.deleteMember(id); }
        catch (Exception e) { return Result.fail("الداتابيز رفضت الحذف: " + e.getMessage()); }
        removeEverywhere(id);
        String warn = pushUndo(new UndoAction(UndoAction.DELETE, current.copy(), null, "حذف " + current.fullName));
        addLog("حذف عضو: " + current.fullName + " (#" + id + ")");
        return Result.ok("تم حذف " + current.fullName + warn);
    }

    private void removeEverywhere(final int id) {
        members.remove(x -> x.id == id);
        sorted.remove(x -> x.id == id);
        // attendance rows of this member are deleted in MySQL by ON DELETE CASCADE
        while (true) {
            DoublyLinkedList.Node<Attendance> n = attendance.findNode(a -> a.memberId == id);
            if (n == null) break;
            if (n == attendanceCursor) attendanceCursor = n.next != null ? n.next : n.prev;
            attendance.unlink(n);
        }
        // the member may still be inside the queue: it is skipped when dequeued (see callNext)
    }

    /** Linear Search over the registration-order list. */
    public synchronized SinglyLinkedListTail<Member> search(String text, final String field) {
        final String q = text.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return members.findAll(m -> true);
        return members.findAll(m -> {
            switch (field) {
                case "id":    return String.valueOf(m.id).equals(q);
                case "name":  return m.fullName.toLowerCase(Locale.ROOT).contains(q);
                case "phone": return digits(m.phone).contains(digits(q)) && !digits(q).isEmpty();
                case "email": return m.email.toLowerCase(Locale.ROOT).contains(q);
                default:
                    return String.valueOf(m.id).equals(q) || m.fullName.toLowerCase(Locale.ROOT).contains(q)
                            || (!digits(q).isEmpty() && digits(m.phone).contains(digits(q)))
                            || m.email.toLowerCase(Locale.ROOT).contains(q);
            }
        });
    }

    // ------------------------------------------------------------------ Undo (Stack)

    private String pushUndo(UndoAction action) {
        try {
            undo.push(action);
            return "";
        } catch (StructureException e) {       // Overflow of the array stack
            addLog("Overflow: الـ Undo Stack مليان");
            return " — تنبيه: " + e.getMessage() + "، العملية دي مش هينفع ترجع فيها";
        }
    }

    public synchronized Result undoLast() {
        UndoAction a;
        try { a = undo.pop(); }
        catch (StructureException e) { return Result.fail(e.getMessage()); }   // Underflow
        try {
            final int id = a.member != null ? a.member.id : -1;
            switch (a.type) {
                case UndoAction.ADD: {
                    if (members.find(x -> x.id == id) == null) return Result.fail("العضو اتحذف بالفعل");
                    if (db != null) db.deleteMember(id);
                    removeEverywhere(id);
                    break;
                }
                case UndoAction.UPDATE: {
                    Member current = members.find(x -> x.id == id);
                    if (current == null) return Result.fail("العضو مش موجود عشان نرجع تعديله");
                    if (db != null) db.updateMember(a.member);
                    applyValues(current, a.member);
                    break;
                }
                case UndoAction.DELETE: {
                    if (members.find(x -> x.id == id) != null) return Result.fail("العضو موجود بالفعل");
                    Member back = a.member.copy();
                    if (db != null) db.restoreMember(back);
                    back.reviewed = false;               // its review row was removed by CASCADE
                    members.sortedInsert(back, BY_ID);   // back to its place in registration order
                    sorted.sortedInsert(back, BY_NAME);
                    refillQueue();
                    break;
                }
                case UndoAction.CHECKIN: {
                    final int attId = a.attendance.id;
                    DoublyLinkedList.Node<Attendance> n = attendance.findNode(x -> x.id == attId);
                    if (n == null) return Result.fail("الحضور ده اتشال بالفعل");
                    if (db != null) db.deleteAttendance(attId);
                    if (n == attendanceCursor) attendanceCursor = n.next != null ? n.next : n.prev;
                    attendance.unlink(n);
                    break;
                }
                default: break;
            }
        } catch (Exception e) {
            return Result.fail("الداتابيز رفضت التراجع: " + e.getMessage());
        }
        addLog("Undo: " + a.label);
        return Result.ok("تم التراجع عن: " + a.label);
    }

    /** Switch between ArrayStack and LinkedStack keeping the same order of steps. */
    public synchronized Result switchStack(String type) {
        MyStack<UndoAction> target = "array".equals(type)
                ? new ArrayStack<UndoAction>(UNDO_ARRAY_CAPACITY) : new LinkedStack<UndoAction>();
        if (target.getClass() == undo.getClass()) return Result.ok("الـ Stack أصلاً " + undo.kind());
        // pop everything into a temporary stack (order reversed: oldest on top)
        LinkedStack<UndoAction> temp = new LinkedStack<>();
        while (!undo.isEmpty()) temp.push(undo.pop());
        int dropped = 0;
        int extra = target.capacity() < 0 ? 0 : Math.max(0, temp.size() - target.capacity());
        while (!temp.isEmpty()) {
            UndoAction step = temp.pop();          // oldest first
            if (extra > 0) { extra--; dropped++; continue; }   // keep only the newest steps
            target.push(step);
        }
        undo = target;
        String msg = "تم التحويل إلى " + undo.kind() + (dropped > 0 ? " (اتشال أقدم " + dropped + " خطوة عشان السعة 10)" : "");
        addLog(msg);
        return Result.ok(msg);
    }

    // ------------------------------------------------------------------ Review queue (Queue)

    /** Put waiting (not reviewed) members in the queue until it is full. */
    private void refillQueue() {
        final int[] left = {0};
        members.forEach(m -> {
            if (m.reviewed || m.queued) return;
            if (reviewQueue.isFull()) { left[0]++; return; }
            reviewQueue.enqueue(m);
            m.queued = true;
        });
        if (left[0] > 0 && left[0] != waitingOutsideQueue) {
            addLog("Overflow: الطابور مليان (" + reviewQueue.capacity() + ") و " + left[0] + " طلب مستني بره");
        }
        waitingOutsideQueue = left[0];
    }

    /** Dequeue the next registration request: the admin called him. */
    public synchronized Result callNext() {
        while (true) {
            Member m;
            try { m = reviewQueue.dequeue(); }
            catch (StructureException e) { return Result.fail(e.getMessage() + " — مفيش طلبات مستنية"); }
            m.queued = false;
            final int id = m.id;
            final Member dequeued = m;
            // deleted meanwhile (or replaced by Undo with a new copy) -> skip it
            if (members.find(x -> x == dequeued) == null) { refillQueue(); continue; }
            try { if (db != null) db.markReviewed(id); }
            catch (Exception e) { return Result.fail("الداتابيز: " + e.getMessage()); }
            m.reviewed = true;
            refillQueue();
            addLog("Dequeue: تمت مراجعة طلب " + m.fullName);
            return Result.ok("اتصل بـ " + m.fullName + " على " + m.phone + " (" + m.plan + ")");
        }
    }

    public synchronized Result switchQueue(String type) {
        MyQueue<Member> target = "array".equals(type)
                ? new CircularArrayQueue<Member>(QUEUE_ARRAY_CAPACITY) : new LinkedQueue<Member>();
        if (target.getClass() == reviewQueue.getClass()) return Result.ok("الطابور أصلاً " + reviewQueue.kind());
        while (!reviewQueue.isEmpty()) {
            Member m = reviewQueue.dequeue();
            if (!target.isFull()) target.enqueue(m); else m.queued = false;   // waits outside
        }
        reviewQueue = target;
        refillQueue();
        String msg = "تم التحويل إلى " + reviewQueue.kind();
        addLog(msg);
        return Result.ok(msg);
    }

    // ------------------------------------------------------------------ Attendance (Doubly, no tail)

    public synchronized Result checkIn(final int memberId) {
        Member m = members.find(x -> x.id == memberId);
        if (m == null) return Result.fail("مفيش عضو برقم #" + memberId);
        if (attendance.find(a -> a.memberId == memberId) != null) return Result.fail(m.fullName + " سجل حضور النهارده بالفعل");
        Attendance a;
        try {
            a = db != null ? db.insertCheckIn(m) : new Attendance(offlineNextId++, m.id, m.fullName, now("hh:mm a"));
        } catch (Exception e) { return Result.fail("الداتابيز: " + e.getMessage()); }
        attendance.addFirst(a);          // O(1)
        attendanceCursor = attendance.getHead();
        String warn = pushUndo(new UndoAction(UndoAction.CHECKIN, m.copy(), a, "حضور " + m.fullName));
        addLog("تسجيل حضور: " + m.fullName);
        return Result.ok("تم تسجيل حضور " + m.fullName + warn);
    }

    public synchronized Result removeCurrentAttendance() {
        DoublyLinkedList.Node<Attendance> n = attendanceCursor;
        if (n == null) return Result.fail("كشف الحضور فاضي");
        try { if (db != null) db.deleteAttendance(n.data.id); }
        catch (Exception e) { return Result.fail("الداتابيز: " + e.getMessage()); }
        attendanceCursor = n.next != null ? n.next : n.prev;
        attendance.unlink(n);           // O(1) thanks to prev
        addLog("إلغاء حضور: " + n.data.memberName);
        return Result.ok("تم إلغاء حضور " + n.data.memberName);
    }

    public synchronized Result moveCursor(boolean forward) {
        if (attendanceCursor == null) return Result.fail("كشف الحضور فاضي");
        DoublyLinkedList.Node<Attendance> to = forward ? attendanceCursor.next : attendanceCursor.prev;
        if (to == null) return Result.fail(forward ? "ده آخر واحد في الكشف" : "ده أول واحد في الكشف");
        attendanceCursor = to;
        return Result.ok("");
    }

    // ------------------------------------------------------------------ helpers

    private void addLog(String text) {
        log.addFirst(new LogEntry(now("hh:mm:ss a"), text));   // O(1)
        log.trimTo(LOG_MAX);
    }

    private static String now(String pattern) {
        return new SimpleDateFormat(pattern, Locale.ENGLISH).format(new Date());
    }

    private void loadDemoData() {
        String[][] demo = {
            {"أحمد محمود", "01012345678", "ahmed@mail.com", "الباقة الشهرية", "بناء العضلات"},
            {"محمد علي", "01123456789", "", "باقة 3 شهور", "حرق الدهون"},
            {"Youssef Magdy", "01234567890", "youssef@mail.com", "الباقة السنوية", "رفع اللياقة"},
            {"سارة حسن", "01098765432", "", "باقة 6 شهور", "تأهيل ومرونة"},
            {"خالد إبراهيم", "01555555555", "khaled@mail.com", "باقة 3 شهور", "بناء العضلات"},
            {"Mona Adel", "01066666666", "", "الباقة الشهرية", "حرق الدهون"},
        };
        for (String[] d : demo) {
            Member m = new Member(offlineNextId++, d[0], d[1], d[2], d[3], d[4], "", now("yyyy-MM-dd HH:mm:ss"));
            addLoadedMember(m);
        }
        refillQueue();
        addLog("وضع تجريبي بدون داتابيز: تم تحميل " + members.size() + " أعضاء تجريبيين");
    }

    /** Result of any operation: success flag + message for the screen. */
    public static class Result {
        public final boolean ok;
        public final String message;
        private Result(boolean ok, String message) { this.ok = ok; this.message = message; }
        public static Result ok(String m) { return new Result(true, m); }
        public static Result fail(String m) { return new Result(false, m); }
    }
}
