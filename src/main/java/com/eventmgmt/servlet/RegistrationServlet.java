package com.eventmgmt.servlet;

import com.eventmgmt.DatabaseManager;
import com.eventmgmt.model.Registration;
import java.io.IOException;
import javax.servlet.http.*;
import org.json.*;

public class RegistrationServlet extends HttpServlet {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            String ev = req.getParameter("eventId");
            JSONArray arr = new JSONArray();
            for (Registration r : db.getRegistrations(ev == null || ev.isEmpty() ? null : Integer.valueOf(ev))) arr.put(r.toJson());
            ApiUtil.send(res, 200, arr);
        } catch (NumberFormatException e) { ApiUtil.error(res, 400, "Bad eventId");
        } catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }

    /** Body: {eventId, studentId} or {eventId, name, email, department} (student auto-created by email). */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            JSONObject b = ApiUtil.body(req);
            int eventId = b.getInt("eventId");
            int studentId = b.has("studentId") ? b.getInt("studentId")
                : db.findOrCreateStudent(b.getString("name").trim(), b.getString("email").trim(), b.optString("department", "CSE"));
            int r = db.register(eventId, studentId);
            if (r == DatabaseManager.NO_EVENT) ApiUtil.error(res, 404, "Event not found");
            else if (r == DatabaseManager.FULL) ApiUtil.error(res, 409, "Event is full");
            else if (r == DatabaseManager.DUPLICATE) ApiUtil.error(res, 409, "Student already registered for this event");
            else ApiUtil.send(res, 201, new JSONObject().put("id", r));
        } catch (JSONException e) { ApiUtil.error(res, 400, "Invalid or missing fields");
        } catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }

    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Integer id = ApiUtil.id(req);
            if (id == null) { ApiUtil.error(res, 400, "Registration id required"); return; }
            if (db.cancelRegistration(id)) ApiUtil.send(res, 200, new JSONObject().put("cancelled", id));
            else ApiUtil.error(res, 404, "Registration not found");
        } catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }
}
