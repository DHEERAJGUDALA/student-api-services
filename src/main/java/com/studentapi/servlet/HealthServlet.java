package com.studentapi.servlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
/**
 * A simple health-check servlet.
 * GET /api/health → returns 200 OK with a plain text message.
 *
 * This is the simplest possible servlet — it extends HttpServlet
 * and overrides doGet() to handle GET requests.
 */
public class HealthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 1. Set the HTTP status code
        response.setStatus(HttpServletResponse.SC_OK);  // 200
        // 2. Tell the client what format the response body is in
        response.setContentType("text/plain");
        // 3. Write the response body
        response.getWriter().write("Student API is running!");
    }
}