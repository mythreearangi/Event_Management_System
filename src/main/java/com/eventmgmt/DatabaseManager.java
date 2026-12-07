package com.eventmgmt;

import com.eventmgmt.model.*;
import java.sql.*;
import java.util.*;
import org.json.JSONObject;

/** Singleton that owns all SQLite access. Every query uses PreparedStatement. */
public class DatabaseManager {
    public static final int FULL = -1, DUPLICATE = -2, NO_EVENT = -3;
    private static DatabaseManager instance;
    private final String url;

    private DatabaseManager() { url = "jdbc:sqlite:" + System.getProperty("db.path", "eventmanagement.db"); }
    public static synchronized DatabaseManager getInstance() { if (instance == null) instance = new DatabaseManager(); return instance; }

    public Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys = ON"); }
        return c;
    }

    public void init() throws SQLException {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS events (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, date TEXT NOT NULL, venue TEXT NOT NULL, capacity INTEGER NOT NULL DEFAULT 100, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS students (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT UNIQUE NOT NULL, department TEXT DEFAULT 'CSE')");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS registrations (id INTEGER PRIMARY KEY AUTOINCREMENT, event_id INTEGER NOT NULL REFERENCES events(id) ON DELETE CASCADE, student_id INTEGER NOT NULL REFERENCES students(id) ON DELETE CASCADE, registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, status TEXT DEFAULT 'CONFIRMED', UNIQUE(event_id, student_id))");
        }
        System.out.println("Database initialised: " + url.substring(12));
    }

    // ---------- events ----------
    public int createEvent(String name, String date, String venue, int capacity) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO events(name,date,venue,capacity) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, name); p.setString(2, date); p.setString(3, venue); p.setInt(4, capacity);
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { return k.next() ? k.getInt(1) : -1; }
        }
    }

    public List<Event> getEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        try (Connection c = getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                "SELECT e.*, (SELECT COUNT(*) FROM registrations x WHERE x.event_id=e.id) AS reg FROM events e ORDER BY e.date, e.id")) {
            while (r.next()) {
                Event e = new Event();
                e.setId(r.getInt("id")); e.setName(r.getString("name")); e.setDate(r.getString("date"));
                e.setVenue(r.getString("venue")); e.setCapacity(r.getInt("capacity"));
                e.setRegistered(r.getInt("reg")); e.setCreatedAt(r.getString("created_at"));
                list.add(e);
            }
        }
        return list;
    }

    public boolean deleteEvent(int id) throws SQLException { return delete("DELETE FROM events WHERE id=?", id); }

    /** Seats left, or -1 if the event does not exist. */
    public int remaining(int eventId) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(
                "SELECT capacity - (SELECT COUNT(*) FROM registrations WHERE event_id=?) FROM events WHERE id=?")) {
            p.setInt(1, eventId); p.setInt(2, eventId);
            try (ResultSet r = p.executeQuery()) { return r.next() ? r.getInt(1) : -1; }
        }
    }

    // ---------- students ----------
    /** Returns the existing student's id for this email, or creates a new student. */
    public int findOrCreateStudent(String name, String email, String dept) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement("SELECT id FROM students WHERE email=?")) {
            p.setString(1, email);
            try (ResultSet r = p.executeQuery()) { if (r.next()) return r.getInt(1); }
        }
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO students(name,email,department) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, name); p.setString(2, email); p.setString(3, dept);
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { return k.next() ? k.getInt(1) : -1; }
        }
    }

    public List<Student> getStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection c = getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT * FROM students ORDER BY name")) {
            while (r.next()) {
                Student st = new Student();
                st.setId(r.getInt("id")); st.setName(r.getString("name")); st.setEmail(r.getString("email")); st.setDepartment(r.getString("department"));
                list.add(st);
            }
        }
        return list;
    }

    // ---------- registrations ----------
    /** Returns new registration id, or FULL / DUPLICATE / NO_EVENT. Synchronized so capacity can't be oversold. */
    public synchronized int register(int eventId, int studentId) throws SQLException {
        int left = remaining(eventId);
        if (left < 0) return NO_EVENT;
        if (left == 0) return FULL;
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO registrations(event_id,student_id) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setInt(1, eventId); p.setInt(2, studentId);
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { return k.next() ? k.getInt(1) : -1; }
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) return DUPLICATE;
            throw e;
        }
    }

    public List<Registration> getRegistrations(Integer eventId) throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.*, s.name sname, s.email semail, e.name ename FROM registrations r "
                   + "JOIN students s ON s.id=r.student_id JOIN events e ON e.id=r.event_id"
                   + (eventId != null ? " WHERE r.event_id=?" : "") + " ORDER BY r.id DESC";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (eventId != null) p.setInt(1, eventId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Registration g = new Registration();
                    g.setId(r.getInt("id")); g.setEventId(r.getInt("event_id")); g.setStudentId(r.getInt("student_id"));
                    g.setRegistrationDate(r.getString("registration_date")); g.setStatus(r.getString("status"));
                    g.setStudentName(r.getString("sname")); g.setStudentEmail(r.getString("semail")); g.setEventName(r.getString("ename"));
                    list.add(g);
                }
            }
        }
        return list;
    }

    public boolean cancelRegistration(int id) throws SQLException { return delete("DELETE FROM registrations WHERE id=?", id); }

    // ---------- dashboard ----------
    public JSONObject stats() throws SQLException {
        try (Connection c = getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                "SELECT (SELECT COUNT(*) FROM events), (SELECT COUNT(*) FROM students), (SELECT COUNT(*) FROM registrations),"
              + " (SELECT COUNT(*) FROM events WHERE date >= date('now')), (SELECT COALESCE(SUM(capacity),0) FROM events)")) {
            r.next();
            return new JSONObject().put("events", r.getInt(1)).put("students", r.getInt(2))
                .put("registrations", r.getInt(3)).put("upcoming", r.getInt(4)).put("capacity", r.getInt(5));
        }
    }

    private boolean delete(String sql, int id) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) { p.setInt(1, id); return p.executeUpdate() > 0; }
    }
}
