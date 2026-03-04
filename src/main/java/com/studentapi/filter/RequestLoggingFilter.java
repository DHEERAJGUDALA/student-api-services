package com.studentapi.filter;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
/**
 * Logs every HTTP request: method, URL, status code, and duration.
 *
 * In Spring, you'd use a HandlerInterceptor or a OncePerRequestFilter.
 * The concept is identical — intercept the request, do something before/after,
 * then pass it along.
 *
 * Filter lifecycle:
 *   1. init()    — called once when Tomcat starts (like @PostConstruct)
 *   2. doFilter() — called for EVERY matching request
 *   3. destroy()  — called once when Tomcat stops (like @PreDestroy)
 */
public class RequestLoggingFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) {
        System.out.println("[LoggingFilter] Initialized");
    }
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {
        // Cast to HTTP-specific types (Filter interface is protocol-agnostic)
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        // Capture start time
        long startTime = System.currentTimeMillis();
        // Log the incoming request
        String method = request.getMethod();
        String uri = request.getRequestURI();
        // *** CRITICAL: pass the request to the next filter or servlet ***
        // Without this line, the request dies here and the client gets nothing.
        // This is the "chain of responsibility" pattern.
        chain.doFilter(request, response);
        // After the servlet has processed the request, log the result
        long duration = System.currentTimeMillis() - startTime;
        int statusCode = response.getStatus();
        System.out.printf("[%s] %s %s → %d (%dms)%n",
                Thread.currentThread().getName(), method, uri, statusCode, duration);
    }
    @Override
    public void destroy() {
        System.out.println("[LoggingFilter] Destroyed");
    }
}