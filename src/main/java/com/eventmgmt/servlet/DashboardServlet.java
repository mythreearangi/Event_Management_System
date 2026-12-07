package com.eventmgmt.servlet;

import com.eventmgmt.DatabaseManager;
import java.io.IOException;
import javax.servlet.http.*;

public class DashboardServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try { ApiUtil.send(res, 200, DatabaseManager.getInstance().stats()); }
        catch (Exception e) { ApiUtil.error(res, 500, e.getMessage()); }
    }
}
