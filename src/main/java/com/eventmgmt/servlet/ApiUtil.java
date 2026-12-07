package com.eventmgmt.servlet;

import java.io.*;
import javax.servlet.http.*;
import org.json.JSONObject;

final class ApiUtil {
    private ApiUtil() {}
    static JSONObject body(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = req.getReader()) { String l; while ((l = br.readLine()) != null) sb.append(l); }
        return sb.length() == 0 ? new JSONObject() : new JSONObject(sb.toString());
    }
    static void send(HttpServletResponse r, int code, Object json) throws IOException {
        r.setStatus(code); r.setContentType("application/json"); r.setCharacterEncoding("UTF-8");
        r.getWriter().write(json.toString());
    }
    static void error(HttpServletResponse r, int code, String msg) throws IOException { send(r, code, new JSONObject().put("error", msg)); }
    /** First path segment as int (e.g. /5/capacity -> 5), or null. */
    static Integer id(HttpServletRequest req) {
        String p = req.getPathInfo();
        if (p == null) return null;
        String[] parts = p.split("/");
        try { return parts.length > 1 ? Integer.valueOf(parts[1]) : null; } catch (NumberFormatException e) { return null; }
    }
}
