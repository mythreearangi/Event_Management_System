package com.eventmgmt.servlet;

import com.eventmgmt.DatabaseManager;
import com.eventmgmt.model.Event;
import java.io.IOException;
import javax.servlet.http.*;
import org.json.*;

public class EventServlet extends HttpServlet {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Integer id = ApiUtil.id(req);
            if (id == null) {
                JSONArray arr = new JSONArray();
                for (Event e : db.getEvents()) arr.put(e.toJson());
                ApiUtil.send(res, 200, arr);
            } else if (req.getPathInfo().endsWith("/capacity")) {
                int left = db.remaining(id);
                if (left < 0) ApiUtil.error(res, 404, "Event not found");
                else ApiUtil.send(res, 200, new JSONObject().put("eventId", id).put("remaining", left));
            } else ApiUtil.error(res, 400, "Bad request");
        } catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            JSONObject b = ApiUtil.body(req);
            String name = b.optString("name", "").trim(), date = b.optString("date", "").trim(), venue = b.optString("venue", "").trim();
            int cap = b.optInt("capacity", 100);
            if (name.isEmpty() || date.isEmpty() || venue.isEmpty() || cap <= 0) { ApiUtil.error(res, 400, "name, date, venue and positive capacity are required"); return; }
            int id = db.createEvent(name, date, venue, cap);
            System.out.println("[API] POST /api/events created event ID " + id + ": " + name);
            ApiUtil.send(res, 201, new JSONObject().put("id", id));
        } catch (JSONException e) { ApiUtil.error(res, 400, "Invalid JSON");
        } catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }

    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Integer id = ApiUtil.id(req);
            if (id == null) { ApiUtil.error(res, 400, "Event id required"); return; }
            if (db.deleteEvent(id)) ApiUtil.send(res, 200, new JSONObject().put("deleted", id));
            else ApiUtil.error(res, 404, "Event not found");
        } catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }
}
