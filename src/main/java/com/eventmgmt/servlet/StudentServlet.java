package com.eventmgmt.servlet;

import com.eventmgmt.DatabaseManager;
import com.eventmgmt.model.Student;
import java.io.IOException;
import javax.servlet.http.*;
import org.json.*;

public class StudentServlet extends HttpServlet {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            JSONArray arr = new JSONArray();
            for (Student s : db.getStudents()) arr.put(s.toJson());
            ApiUtil.send(res, 200, arr);
        } catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            JSONObject b = ApiUtil.body(req);
            String name = b.optString("name", "").trim(), email = b.optString("email", "").trim();
            if (name.isEmpty() || email.isEmpty()) { ApiUtil.error(res, 400, "name and email are required"); return; }
            int id = db.findOrCreateStudent(name, email, b.optString("department", "CSE"));
            ApiUtil.send(res, 201, new JSONObject().put("id", id));
        } catch (JSONException e) { ApiUtil.error(res, 400, "Invalid JSON");
        } catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }
}
