package com.eventmgmt;

import static org.junit.Assert.*;
import java.io.File;
import java.sql.Connection;
import org.junit.BeforeClass;
import org.junit.Test;

public class AppTest {
    static DatabaseManager db;

    @BeforeClass public static void setUp() throws Exception {
        File f = File.createTempFile("evt-test", ".db");
        f.deleteOnExit();
        System.setProperty("db.path", f.getAbsolutePath());
        db = DatabaseManager.getInstance();
        db.init();
    }

    @Test public void testDatabaseInit() throws Exception {
        try (Connection c = db.getConnection()) { assertFalse(c.isClosed()); }
        assertNotNull(db.stats());
        assertSame(db, DatabaseManager.getInstance());
    }

    @Test public void testCreateEvent() throws Exception {
        assertTrue(db.createEvent("Tech Fest", "2026-12-25", "Main Auditorium", 200) > 0);
    }

    @Test public void testRegisterStudent() throws Exception {
        int ev = db.createEvent("Workshop", "2026-12-30", "Lab 1", 5);
        int st = db.findOrCreateStudent("Asha", "asha" + System.nanoTime() + "@x.com", "CSE");
        assertTrue(db.register(ev, st) > 0);
        assertEquals(4, db.remaining(ev));
        assertEquals(DatabaseManager.DUPLICATE, db.register(ev, st));
    }

    @Test public void testPreventOverCapacity() throws Exception {
        int ev = db.createEvent("Tiny", "2026-12-31", "Room 2", 1);
        int s1 = db.findOrCreateStudent("A", "a" + System.nanoTime() + "@x.com", "CSE");
        int s2 = db.findOrCreateStudent("B", "b" + System.nanoTime() + "@x.com", "CSE");
        assertTrue(db.register(ev, s1) > 0);
        assertEquals(DatabaseManager.FULL, db.register(ev, s2));
    }
}
