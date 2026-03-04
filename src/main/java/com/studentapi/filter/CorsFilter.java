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
 * Adds CORS headers to every response, allowing browsers on different
 * origins to call this API.
 *
 * In Spring, this is handled by:
 *   - @CrossOrigin annotation on controllers
 *   - CorsConfigurationSource bean in SecurityFilterChain
 *   - WebMvcConfigurer.addCorsMappings()
 *
 * All three approaches ultimately do the same thing: add these headers.
 */
public class CorsFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) {
    }
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        // Allow any origin (in production, you'd whitelist specific domains)
        response.setHeader("Access-Control-Allow-Origin", "*");
        // Which HTTP methods are allowed
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        // Which headers the client can send
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        // How long the browser can cache the preflight response (1 hour)
        response.setHeader("Access-Control-Max-Age", "3600");
        // Handle preflight OPTIONS request — return immediately, don't hit the servlet
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;  // Stop the chain — preflight doesn't need to reach the servlet
        }
        // Not a preflight — continue to the next filter/servlet
        chain.doFilter(request, response);
    }
    @Override
    public void destroy() {
    }
}