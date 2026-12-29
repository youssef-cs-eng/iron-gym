package gym.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gym.ds.ArrayStack;
import gym.ds.CircularArrayQueue;
import gym.ds.DoublyLinkedList;
import gym.ds.FixedArray;
import gym.ds.MyQueue;
import gym.ds.MyStack;
import gym.ds.SinglyLinkedListTail;
import gym.model.Attendance;
import gym.model.Member;
import gym.model.Plan;
import gym.service.Benchmark;
import gym.service.GymService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Small web server (built into Java) that:
 *   GET  /              -> the Data Structures dashboard page (works on PC and phone)
 *   GET  /api/state     -> all structures as JSON (also pulls new website registrations)
 *   POST /api/...       -> operations (add, update, delete, undo, queue, attendance ...)
 * Listens on 0.0.0.0 so a phone on the same Wi-Fi can open it.
 */
public class DsServer {

    private final GymService service;
    private final Path dashboardFile;
    private final int port;

    public DsServer(GymService service, Path dashboardFile, int port) {
        this.service = service;
        this.dashboardFile = dashboardFile;
        this.port = port;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", this::handle);
        server.start();
    }

    private void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            String query = ex.getRequestURI().getRawQuery();
            String method = ex.getRequestMethod();
            if (path.equals("/") || path.equals("/index.html")) {
                send(ex, 200, "text/html; charset=utf-8", Files.readAllBytes(dashboardFile));
                return;
            }
            if (path.equals("/api/state") && method.equals("GET")) {
                service.syncFromDatabase();
                sendJson(ex, 200, stateJson(param(query, "q"), param(query, "field"), param(query, "order")));
                return;
            }
            if (path.equals("/api/benchmark") && method.equals("GET")) {
                sendJson(ex, 200, benchmarkJson());
                return;
            }
            if (method.equals("POST") && path.startsWith("/api/")) {
                String body = readBody(ex);
                GymService.Result r = action(path.substring(5), body);
                Json j = new Json().beginObject().field("ok", r.ok).field("message", r.message).endObject();
                sendJson(ex, r.ok ? 200 : 422, j.toString());
                return;
            }
            send(ex, 404, "text/plain; charset=utf-8", "Not found".getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
            Json j = new Json().beginObject().field("ok", false).field("message", "Server error: " + e.getMessage()).endObject();
            sendJson(ex, 500, j.toString());
        }
    }

    // ------------------------------------------------------------------ operations

    private GymService.Result action(String name, String body) {
        switch (name) {
            case "add":       return service.addMember(memberFrom(body, 0));
            case "update":    return service.updateMember(memberFrom(body, toInt(param(body, "id"))));
            case "delete":    return service.deleteMember(toInt(param(body, "id")));
            case "undo":      return service.undoLast();
            case "stack":     return service.switchStack(param(body, "type"));
            case "queue":     return service.switchQueue(param(body, "type"));
            case "callnext":  return service.callNext();
            case "checkin":   return service.checkIn(toInt(param(body, "id")));
            case "att-remove":return service.removeCurrentAttendance();
            case "att-next":  return service.moveCursor(true);
            case "att-prev":  return service.moveCursor(false);
            case "reload":
                service.fullReload();
                return GymService.Result.ok(service.isOnline() ? "تمت إعادة التحميل من قاعدة البيانات" : "وضع تجريبي: مفيش داتابيز نعيد التحميل منها");
            default:          return GymService.Result.fail("Unknown action: " + name);
        }
    }

    private static Member memberFrom(String body, int id) {
        return new Member(id, param(body, "fullName").trim(), param(body, "phone").trim(),
                param(body, "email").trim(), param(body, "plan").trim(), param(body, "goal").trim(),
                param(body, "message").trim(), "");
    }

    // ------------------------------------------------------------------ JSON of all structures

    private String stateJson(String q, String field, String order) {
        synchronized (service) {
            Json j = new Json().beginObject();
            j.key("db").beginObject().field("online", service.isOnline()).field("status", service.dbStatus()).endObject();

            // Array: plans + counters
            FixedArray<Plan> plans = service.plans();
            FixedArray<Integer> counts = service.planCounts();
            j.key("plans").beginArray();
            for (int i = 0; i < plans.length(); i++) {
                Plan p = plans.get(i);
                j.beginObject().field("index", i).field("name", p.name).field("price", p.price)
                        .field("count", counts.get(i)).endObject();
            }
            j.endArray();
            j.key("goals").beginArray();
            for (int i = 0; i < service.goals().length(); i++) j.value(service.goals().get(i));
            j.endArray();

            // Singly with tail: registration order
            j.key("members");
            memberArray(j, service.members());
            j.field("membersSize", service.members().size());

            // Linear search result
            if (q != null && !q.trim().isEmpty()) {
                SinglyLinkedListTail<Member> found = service.search(q, field == null ? "all" : field);
                j.key("results");
                memberArray(j, found);
            } else {
                j.key("results").nullValue();
            }

            // Doubly with tail: sorted by name (head -> tail, or tail -> head)
            final Json jj = j;
            boolean desc = "desc".equals(order);
            j.field("order", desc ? "desc" : "asc");
            j.key("sorted").beginArray();
            if (desc) service.sorted().forEachReverse(m -> memberObject(jj, m));
            else service.sorted().forEach(m -> memberObject(jj, m));
            j.endArray();

            // Singly without tail: log
            j.key("log").beginArray();
            service.log().forEach(e -> jj.beginObject().field("time", e.time).field("text", e.text).endObject());
            j.endArray();

            // Stack
            MyStack<gym.model.UndoAction> st = service.undo();
            j.key("undo").beginObject().field("kind", st.kind()).field("size", st.size())
                    .field("capacity", st.capacity()).field("isArray", st instanceof ArrayStack);
            j.key("items").beginArray();
            st.forEachFromTop(a -> jj.value(a.label));
            j.endArray();
            if (st instanceof ArrayStack) {
                ArrayStack<gym.model.UndoAction> as = (ArrayStack<gym.model.UndoAction>) st;
                j.field("top", as.topIndex());
                j.key("slots").beginArray();
                for (int i = 0; i < as.capacity(); i++) {
                    if (as.slot(i) == null) j.nullValue(); else j.value(as.slot(i).label);
                }
                j.endArray();
            }
            j.endObject();

            // Queue
            MyQueue<Member> qu = service.reviewQueue();
            j.key("queue").beginObject().field("kind", qu.kind()).field("size", qu.size())
                    .field("capacity", qu.capacity()).field("isArray", qu instanceof CircularArrayQueue)
                    .field("waitingOutside", service.waitingOutsideQueue());
            j.key("items").beginArray();
            qu.forEachFromFront(m -> memberObject(jj, m));
            j.endArray();
            if (qu instanceof CircularArrayQueue) {
                CircularArrayQueue<Member> cq = (CircularArrayQueue<Member>) qu;
                j.field("front", cq.frontIndex()).field("rear", cq.rearIndex());
                j.key("slots").beginArray();
                for (int i = 0; i < cq.capacity(); i++) {
                    if (cq.slot(i) == null) j.nullValue(); else j.value(cq.slot(i).fullName);
                }
                j.endArray();
            }
            j.endObject();

            // Doubly without tail: attendance
            DoublyLinkedList<Attendance> att = service.attendance();
            j.key("attendance").beginObject()
                    .field("cursor", service.attendanceCursor() == null ? -1 : att.indexOf(service.attendanceCursor()));
            j.key("items").beginArray();
            att.forEach(a -> jj.beginObject().field("id", a.id).field("memberId", a.memberId)
                    .field("name", a.memberName).field("time", a.time).endObject());
            j.endArray().endObject();

            return j.endObject().toString();
        }
    }

    private static void memberArray(final Json j, SinglyLinkedListTail<Member> list) {
        j.beginArray();
        list.forEach(m -> memberObject(j, m));
        j.endArray();
    }

    private static void memberObject(Json j, Member m) {
        j.beginObject().field("id", m.id).field("fullName", m.fullName).field("phone", m.phone)
                .field("email", m.email).field("plan", m.plan).field("goal", m.goal)
                .field("message", m.message).field("createdAt", m.createdAt)
                .field("reviewed", m.reviewed).endObject();
    }

    private String benchmarkJson() {
        Benchmark.run(1000);   // warm-up
        Json j = new Json().beginObject();
        j.key("sizes").beginArray();
        for (int n : Benchmark.SIZES) j.value(n);
        j.endArray();
        j.key("tests").beginArray();
        for (int t = 0; t < Benchmark.TESTS.length; t++) {
            j.beginObject().field("name", Benchmark.TESTS[t]).field("complexity", Benchmark.COMPLEXITY[t]).endObject();
        }
        j.endArray();
        j.key("ms").beginArray();
        for (int n : Benchmark.SIZES) {
            double[] row = Benchmark.run(n);
            j.beginArray();
            for (double v : row) j.value(v);
            j.endArray();
        }
        j.endArray();
        return j.endObject().toString();
    }

    // ------------------------------------------------------------------ HTTP helpers

    /** Read one value from "a=1&b=2" text (URL-encoded form or query string). */
    static String param(String text, String key) {
        if (text == null || text.isEmpty()) return "";
        for (String pair : text.split("&")) {
            int eq = pair.indexOf('=');
            String k = eq < 0 ? pair : pair.substring(0, eq);
            if (decode(k).equals(key)) return eq < 0 ? "" : decode(pair.substring(eq + 1));
        }
        return "";
    }

    private static String decode(String s) {
        try { return URLDecoder.decode(s, "UTF-8"); } catch (Exception e) { return s; }
    }

    private static int toInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return -1; }
    }

    private static String readBody(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > 100_000) break;   // safety limit
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        send(ex, status, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange ex, int status, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(body); }
    }
}
