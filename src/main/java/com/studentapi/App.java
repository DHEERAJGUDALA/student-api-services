package com.studentapi;
import com.studentapi.filter.RequestLoggingFilter;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import com.studentapi.config.DatabaseConfig;
import com.studentapi.dao.StudentDaoImpl;
import com.studentapi.service.StudentService;
import com.studentapi.servlet.HealthServlet;
import com.studentapi.servlet.StudentServlet;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import com.studentapi.filter.CorsFilter;
public class App {
    public static void main(String[] args) throws Exception {
        // ===== Manual Dependency Injection =====
        // Same wiring as Project 3.2's App.java
        // In Spring, @Autowired and @Bean do this automatically
        StudentDaoImpl studentDao = new StudentDaoImpl(DatabaseConfig.getDataSource());
        StudentService studentService = new StudentService(studentDao);
        // ===== Tomcat Setup =====
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        Context context = tomcat.addContext("", null);
        // Register HealthServlet at /api/health
        Tomcat.addServlet(context, "healthServlet", new HealthServlet());
        context.addServletMappingDecoded("/api/health", "healthServlet");
        // Register StudentServlet at /api/students/*
        // The /* wildcard means this servlet handles ALL URLs under /api/students/
        // This is how one servlet handles both /api/students and /api/students/5
        Tomcat.addServlet(context, "studentServlet", new StudentServlet(studentService));
        context.addServletMappingDecoded("/api/students/*", "studentServlet");
        // ===== Start =====
        tomcat.getConnector();
        // ===== Register Filters =====
        // Order matters: CORS runs first, then logging
        // CORS must be first so preflight OPTIONS requests get headers
        // 1. CORS Filter
        FilterDef corsFilterDef = new FilterDef();
        corsFilterDef.setFilterName("corsFilter");
        corsFilterDef.setFilter(new CorsFilter());
        context.addFilterDef(corsFilterDef);
        FilterMap corsFilterMap = new FilterMap();
        corsFilterMap.setFilterName("corsFilter");
        corsFilterMap.addURLPattern("/*");
        context.addFilterMap(corsFilterMap);
        // 2. Logging Filter
        FilterDef loggingFilterDef = new FilterDef();
        loggingFilterDef.setFilterName("loggingFilter");
        loggingFilterDef.setFilter(new RequestLoggingFilter());
        context.addFilterDef(loggingFilterDef);
        FilterMap loggingFilterMap = new FilterMap();
        loggingFilterMap.setFilterName("loggingFilter");
        loggingFilterMap.addURLPattern("/*");
        context.addFilterMap(loggingFilterMap);
        tomcat.start();
        System.out.println("Server started on http://localhost:8080");
        System.out.println("Health:   GET  http://localhost:8080/api/health");
        System.out.println("Students: GET  http://localhost:8080/api/students");
        // Shutdown hook — clean up database pool when server stops
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down...");
            try {
                tomcat.getServer().stop();
            } catch (Exception e) {
                System.err.println("Error stopping Tomcat: " + e.getMessage());
            }
            DatabaseConfig.close();
        }));
        tomcat.getServer().await();
    }
}