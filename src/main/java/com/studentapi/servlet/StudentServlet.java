package com.studentapi.servlet;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studentapi.dto.ApiResponse;
import com.studentapi.dto.CreateStudentRequest;
import com.studentapi.dto.StudentResponse;
import com.studentapi.exception.DuplicateEntityException;
import com.studentapi.exception.EntityNotFoundException;
import com.studentapi.model.Student;
import com.studentapi.service.StudentService;
import com.studentapi.util.JsonUtil;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
/**
 * Handles all /api/students/* requests.
 *
 * This single servlet replaces what would be an entire @RestController in Spring:
 *   - doGet()    → @GetMapping
 *   - doPost()   → @PostMapping
 *   - doPut()    → @PutMapping
 *   - doDelete() → @DeleteMapping
 *
 * URL parsing (extracting IDs from paths) is what Spring's @PathVariable does automatically.
 * JSON reading/writing is what @RequestBody and @ResponseBody do automatically.
 */
public class StudentServlet extends HttpServlet {
    private final StudentService studentService;
    private final ObjectMapper objectMapper;
    // Constructor injection — same pattern we've used throughout
    public StudentServlet(StudentService studentService) {
        this.studentService = studentService;
        this.objectMapper = JsonUtil.getObjectMapper();
    }
    // ==================== GET — Read ====================
    // GET /api/students      → return all students
    // GET /api/students/5    → return student with id 5
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            Long id = extractIdFromPath(request);
            if (id == null) {
                // GET /api/students — no ID in path, return all
                List<Student> students = studentService.getAllStudents();
                List<StudentResponse> responseList = students.stream()
                        .map(StudentResponse::fromEntity)
                        .toList();
                writeJsonResponse(response, HttpServletResponse.SC_OK, ApiResponse.success(responseList));
            } else {
                // GET /api/students/5 — ID found, return one
                Student student = studentService.getStudentById(id);
                StudentResponse studentResponse = StudentResponse.fromEntity(student);
                writeJsonResponse(response, HttpServletResponse.SC_OK, ApiResponse.success(studentResponse));
            }
        } catch (EntityNotFoundException e) {
            writeJsonResponse(response, HttpServletResponse.SC_NOT_FOUND, ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            writeJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Internal server error"));
        }
    }
    // ==================== POST — Create ====================
    // POST /api/students  (body: JSON with firstName, lastName, email, age)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            // Read JSON from request body and convert to DTO
            // This is what @RequestBody does in Spring
            CreateStudentRequest createRequest = objectMapper.readValue(
                    request.getInputStream(), CreateStudentRequest.class);
            Student created = studentService.createStudent(
                    createRequest.getFirstName(),
                    createRequest.getLastName(),
                    createRequest.getEmail(),
                    createRequest.getAge()
            );
            StudentResponse studentResponse = StudentResponse.fromEntity(created);
            // 201 Created — not 200 OK. A new resource was created.
            writeJsonResponse(response, HttpServletResponse.SC_CREATED, ApiResponse.success(studentResponse));
        } catch (IllegalArgumentException e) {
            // Validation failed (from StudentService)
            writeJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, ApiResponse.error(e.getMessage()));
        } catch (DuplicateEntityException e) {
            // Email already exists
            writeJsonResponse(response, HttpServletResponse.SC_CONFLICT, ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            writeJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Internal server error"));
        }
    }
    // ==================== PUT — Update ====================
    // PUT /api/students/5  (body: JSON with firstName, lastName, email, age)
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            Long id = extractIdFromPath(request);
            if (id == null) {
                writeJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Student ID is required in the URL: PUT /api/students/{id}"));
                return;
            }
            CreateStudentRequest updateRequest = objectMapper.readValue(
                    request.getInputStream(), CreateStudentRequest.class);
            Student updated = studentService.updateStudent(
                    id,
                    updateRequest.getFirstName(),
                    updateRequest.getLastName(),
                    updateRequest.getEmail(),
                    updateRequest.getAge()
            );
            StudentResponse studentResponse = StudentResponse.fromEntity(updated);
            writeJsonResponse(response, HttpServletResponse.SC_OK, ApiResponse.success(studentResponse));
        } catch (EntityNotFoundException e) {
            writeJsonResponse(response, HttpServletResponse.SC_NOT_FOUND, ApiResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            writeJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, ApiResponse.error(e.getMessage()));
        } catch (DuplicateEntityException e) {
            writeJsonResponse(response, HttpServletResponse.SC_CONFLICT, ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            writeJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Internal server error"));
        }
    }
    // ==================== DELETE — Delete ====================
    // DELETE /api/students/5
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            Long id = extractIdFromPath(request);
            if (id == null) {
                writeJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Student ID is required in the URL: DELETE /api/students/{id}"));
                return;
            }
            studentService.deleteStudent(id);
            // 204 No Content — successful delete, nothing to return
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (EntityNotFoundException e) {
            writeJsonResponse(response, HttpServletResponse.SC_NOT_FOUND, ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            writeJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Internal server error"));
        }
    }
    // ==================== HELPER METHODS ====================
    /**
     * Extracts the ID from the URL path.
     *
     * /api/students     → returns null (no ID)
     * /api/students/    → returns null (trailing slash, no ID)
     * /api/students/5   → returns 5
     * /api/students/abc → throws IllegalArgumentException
     *
     * In Spring, @PathVariable Long id does this automatically.
     */
    private Long extractIdFromPath(HttpServletRequest request) {
        // getPathInfo() returns everything after the servlet mapping
        // If servlet is mapped to /api/students/*, then:
        //   /api/students      → pathInfo = null
        //   /api/students/     → pathInfo = "/"
        //   /api/students/5    → pathInfo = "/5"
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            return null;
        }
        // Remove leading slash: "/5" → "5"
        String idString = pathInfo.substring(1);
        try {
            return Long.parseLong(idString);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid student ID: " + idString);
        }
    }
    /**
     * Writes a JSON response with the given status code and body.
     *
     * This is what Spring does automatically when you return an object
     * from a @RestController method — it serializes it to JSON and sets
     * the Content-Type header.
     */
    private void writeJsonResponse(HttpServletResponse response, int statusCode, Object body)
            throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}