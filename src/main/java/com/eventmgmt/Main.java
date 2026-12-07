package com.eventmgmt;

import com.eventmgmt.servlet.*;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.*;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("port", "8081"));   // 8080 is left free for Jenkins
        DatabaseManager.getInstance().init();

        Server server = new Server(port);
        ServletContextHandler ctx = new ServletContextHandler(ServletContextHandler.SESSIONS);
        ctx.setContextPath("/");
        ctx.addServlet(new ServletHolder(new EventServlet()), "/api/events/*");
        ctx.addServlet(new ServletHolder(new RegistrationServlet()), "/api/registrations/*");
        ctx.addServlet(new ServletHolder(new StudentServlet()), "/api/students/*");
        ctx.addServlet(new ServletHolder(new DashboardServlet()), "/api/dashboard");

        ServletHolder files = new ServletHolder("default", DefaultServlet.class);
        files.setInitParameter("resourceBase", Main.class.getResource("/webapp").toExternalForm());
        files.setInitParameter("dirAllowed", "false");
        files.setInitParameter("maxCacheSize", "0");
        ctx.addServlet(files, "/");
        ctx.setWelcomeFiles(new String[] { "index.html" });

        server.setHandler(ctx);
        server.start();
        System.out.println("Event Management System started at http://localhost:" + port);
        server.join();
    }
}
