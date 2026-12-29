package gym;

import gym.db.Database;
import gym.service.GymService;
import gym.web.DsServer;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Enumeration;

/**
 * Start point of the Data Structures part of IRON GYM.
 *   1) read the database settings from ../iron_gym/config.php
 *   2) connect to MySQL (same database as the website) - or run in demo mode
 *   3) load all members into our structures
 *   4) start the dashboard web server on port 8080
 */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = 8080;
        Path config = Paths.get("..", "iron_gym", "config.php");
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--port")) port = Integer.parseInt(args[i + 1]);
            if (args[i].equals("--config")) config = Paths.get(args[i + 1]);
        }

        Database db = null;
        String status;
        try {
            Database candidate;
            if (Files.exists(config)) {
                candidate = Database.fromConfigPhp(config);
                System.out.println("[i] Database settings read from " + config.toAbsolutePath().normalize());
            } else {
                // XAMPP default settings (same values as the original config.php)
                candidate = new Database("127.0.0.1", "iron_gym", "root", "");
                System.out.println("[i] config.php not found -> using XAMPP defaults (root, no password)");
            }
            candidate.ensureTables();
            db = candidate;
            status = "متصل: " + db.describe();
            System.out.println("[OK] Connected to MySQL: " + db.describe());
        } catch (Exception e) {
            status = "وضع تجريبي (مش متصل بالداتابيز): " + e.getMessage();
            System.out.println("[!] MySQL is not available -> DEMO mode with sample data.");
            System.out.println("    Reason: " + e.getMessage());
            System.out.println("    Start MySQL from XAMPP and import iron_gym/database.sql, then run again.");
        }

        GymService service = new GymService(db, status);
        service.fullReload();

        Path page = Paths.get("web", "dashboard.html");
        if (!Files.exists(page)) {
            System.out.println("[X] web/dashboard.html not found. Run the program from inside the ds-java folder.");
            return;
        }
        new DsServer(service, page, port).start();

        System.out.println();
        System.out.println("IRON GYM - Data Structures dashboard is running");
        System.out.println("  On this PC:   http://localhost:" + port);
        for (String ip : lanAddresses()) {
            System.out.println("  On the phone: http://" + ip + ":" + port + "   (same Wi-Fi)");
        }
        System.out.println("Press Ctrl+C to stop.");
    }

    /** IPv4 addresses of this PC on the local network (for opening from a phone). */
    private static String[] lanAddresses() {
        String found = "";
        try {
            Enumeration<NetworkInterface> nics = NetworkInterface.getNetworkInterfaces();
            while (nics.hasMoreElements()) {
                NetworkInterface nic = nics.nextElement();
                if (!nic.isUp() || nic.isLoopback() || nic.isVirtual()) continue;
                Enumeration<InetAddress> addrs = nic.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress a = addrs.nextElement();
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) found += a.getHostAddress() + " ";
                }
            }
        } catch (Exception ignored) { }
        String trimmed = found.trim();
        return trimmed.isEmpty() ? new String[0] : trimmed.split(" ");
    }
}
