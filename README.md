#  REST API with Servlets + JDBC — Teaching Guide

## What We Built
A fully functional REST API for Student CRUD operations using raw Servlets, Embedded Tomcat, and Jackson — the exact foundation that Spring Boot's @RestController abstracts away.

---

## Architecture Overview

```
Client (curl/Postman/browser)
    |
    | HTTP Request
    v
CorsFilter          ← Adds CORS headers, handles preflight OPTIONS
    |
RequestLoggingFilter ← Logs method, URL, status code, duration
    |
StudentServlet       ← Routes to doGet/doPost/doPut/doDelete
    |
StudentService       ← Validation, business logic
    |
StudentDaoImpl       ← JDBC + PreparedStatement
    |
HikariCP Pool        ← Connection pooling
    |
PostgreSQL           ← Database
```

---

## Concepts Learned

### 1. Servlets (jakarta.servlet.http.HttpServlet)
- A Servlet is a Java class that handles HTTP requests
- Tomcat (the Servlet Container) manages servlet lifecycle: create → service → destroy
- You extend `HttpServlet` and override `doGet()`, `doPost()`, `doPut()`, `doDelete()`
- `HttpServletRequest` = incoming request (read URL, headers, body)
- `HttpServletResponse` = outgoing response (set status, headers, write body)
- Spring's `DispatcherServlet` IS a Servlet — `@RestController` is just a routing layer on top

### 2. Embedded Tomcat
- Instead of deploying a WAR file to a standalone Tomcat, embed Tomcat as a library
- Your `main()` starts Tomcat programmatically — one JAR, runs anywhere
- Spring Boot does exactly this internally when you use `spring-boot-starter-web`
- Key methods: `tomcat.setPort()`, `tomcat.addContext()`, `Tomcat.addServlet()`, `context.addServletMappingDecoded()`

### 3. REST API Design
- **URLs are nouns, not verbs**: `/api/students` not `/api/getStudents`
- **HTTP method is the verb**: GET=read, POST=create, PUT=update, DELETE=delete
- **ID in URL path**: `GET /api/students/5` not `GET /api/students?id=5`
- **Proper status codes**:
  - 200 OK — successful GET, PUT
  - 201 Created — successful POST
  - 204 No Content — successful DELETE
  - 400 Bad Request — validation error
  - 404 Not Found — resource doesn't exist
  - 409 Conflict — duplicate (unique constraint)
  - 500 Internal Server Error — unexpected failure

### 4. Jackson (JSON Serialization/Deserialization)
- `ObjectMapper` converts Java objects ↔ JSON
- Expensive to create — use singleton pattern (create once, reuse everywhere)
- `objectMapper.readValue(inputStream, Class)` — JSON → Java (deserialization)
- `objectMapper.writeValue(outputStream, object)` — Java → JSON (serialization)
- `JavaTimeModule` required for LocalDateTime support
- `WRITE_DATES_AS_TIMESTAMPS = false` for ISO-8601 format ("2026-03-04T20:30:00")
- In Spring, this is auto-configured — `@RequestBody` and `@ResponseBody` use it transparently

### 5. DTOs (Data Transfer Objects)
- **Never expose entity classes directly through the API**
- `CreateStudentRequest` — what the client sends (no id, no timestamps)
- `StudentResponse` — what the API returns (controlled fields, uses `fromEntity()` factory method)
- DTOs decouple your API contract from your database schema
- If you add a column to the DB, your API doesn't change unless you want it to
- In Spring, same concept — you create request/response DTOs and use them in controller methods

### 6. ApiResponse<T> Envelope Pattern
- Every endpoint returns `{ "success": true/false, "data": ..., "message": ... }`
- Consistent contract for all clients — always check `success` first
- Uses generics `<T>` so `data` can be any type
- Private constructor + static factory methods (`success()` / `error()`) enforce correct usage
- In Spring, you'd wrap this in `ResponseEntity<ApiResponse<T>>`

### 7. Servlet Filters (jakarta.servlet.Filter)
- Middleware that runs before/after every request
- `Filter` interface: `init()`, `doFilter()`, `destroy()`
- `chain.doFilter(request, response)` — passes request to next filter/servlet
- Everything before `chain.doFilter()` = pre-processing
- Everything after `chain.doFilter()` = post-processing
- Filter can break the chain (return without calling chain.doFilter) to reject/handle requests
- **Registration order matters** — filters run in the order they're registered

#### RequestLoggingFilter
- Logs: thread name, HTTP method, URL, status code, response time
- Shows the difference between cold start (first request) and pooled connections

#### CorsFilter
- Adds `Access-Control-Allow-*` headers to every response
- Handles preflight `OPTIONS` requests by returning 200 immediately (breaks the chain)
- Required for any browser-based frontend to call your API from a different origin
- In Spring: `@CrossOrigin`, `CorsConfigurationSource`, or `WebMvcConfigurer.addCorsMappings()`

### 8. URL Path Parsing
- Raw servlets don't have `@PathVariable` — you parse `request.getPathInfo()` manually
- Servlet mapped to `/api/students/*`:
  - `/api/students` → pathInfo = null
  - `/api/students/5` → pathInfo = "/5"
- This is exactly what Spring's `DispatcherServlet` does behind `@PathVariable Long id`

### 9. Shutdown Hook
- `Runtime.getRuntime().addShutdownHook(new Thread(...))` — runs when JVM stops
- Used to gracefully close Tomcat and HikariCP connection pool
- In Spring, `@PreDestroy` and `DisposableBean` handle this automatically

---

## Servlet → Spring Translation Table

| Raw Servlet (what you built) | Spring Equivalent |
|---|---|
| `class StudentServlet extends HttpServlet` | `@RestController class StudentController` |
| `doGet(request, response)` | `@GetMapping("/students")` |
| `doPost(request, response)` | `@PostMapping("/students")` |
| `doPut(request, response)` | `@PutMapping("/students/{id}")` |
| `doDelete(request, response)` | `@DeleteMapping("/students/{id}")` |
| `request.getPathInfo()` + manual parsing | `@PathVariable Long id` |
| `objectMapper.readValue(request.getInputStream(), DTO.class)` | `@RequestBody CreateStudentRequest request` |
| `objectMapper.writeValue(response.getOutputStream(), obj)` | `@ResponseBody` (automatic return) |
| `response.setStatus(201)` | `ResponseEntity.status(HttpStatus.CREATED)` |
| `response.setContentType("application/json")` | Automatic with `@RestController` |
| `Filter` interface | `OncePerRequestFilter`, `HandlerInterceptor` |
| `CorsFilter` | `@CrossOrigin`, `CorsConfigurationSource` |
| `RequestLoggingFilter` | `CommonsRequestLoggingFilter`, `HandlerInterceptor` |
| `Tomcat.addServlet()` + `addServletMappingDecoded()` | Component scanning + `@RequestMapping` |
| Manual DI in `main()` | `@Autowired` / `@Bean` |
| `Runtime.addShutdownHook()` | `@PreDestroy` |
| `new Tomcat().start()` | `SpringApplication.run()` |

---

## Project Structure

```
com.studentapi/
├── App.java                         ← Starts Tomcat, wires dependencies, registers servlets & filters
├── config/
│   └── DatabaseConfig.java          ← HikariCP singleton (from 3.2)
├── dao/
│   ├── StudentDao.java              ← Interface (from 3.2)
│   └── StudentDaoImpl.java          ← JDBC implementation (from 3.2, updated save() to re-fetch)
├── dto/
│   ├── ApiResponse.java             ← Generic envelope: { success, data, message }
│   ├── CreateStudentRequest.java    ← Client input DTO (no id, no timestamps)
│   └── StudentResponse.java         ← API output DTO (controlled fields, fromEntity factory)
├── exception/
│   ├── DatabaseException.java       ← Base unchecked exception (from 3.2)
│   ├── DuplicateEntityException.java ← Unique constraint violation (from 3.2)
│   └── EntityNotFoundException.java  ← Resource not found (from 3.2)
├── filter/
│   ├── CorsFilter.java             ← CORS headers + preflight handling
│   └── RequestLoggingFilter.java    ← Request/response logging with timing
├── model/
│   └── Student.java                 ← Entity (from 3.2)
├── service/
│   └── StudentService.java          ← Business logic + validation (from 3.2)
├── servlet/
│   ├── HealthServlet.java           ← GET /api/health → 200 "running"
│   └── StudentServlet.java          ← Full CRUD: GET/POST/PUT/DELETE /api/students
└── util/
    └── JsonUtil.java                ← Singleton ObjectMapper with JavaTimeModule

src/main/resources/
└── database.properties              ← DB credentials (excluded from git)
```

---

## API Endpoints

| Method | URL | Request Body | Success Code | Response |
|---|---|---|---|---|
| GET | /api/health | — | 200 | "Student API is running!" |
| GET | /api/students | — | 200 | `{ success: true, data: [...] }` |
| GET | /api/students/{id} | — | 200 | `{ success: true, data: {...} }` |
| POST | /api/students | `{ firstName, lastName, email, age }` | 201 | `{ success: true, data: {...} }` |
| PUT | /api/students/{id} | `{ firstName, lastName, email, age }` | 200 | `{ success: true, data: {...} }` |
| DELETE | /api/students/{id} | — | 204 | (empty body) |

### Error Responses
| Scenario | Code | Response |
|---|---|---|
| Student not found | 404 | `{ success: false, message: "Student with id X not found" }` |
| Validation failed | 400 | `{ success: false, message: "First name cannot be null or empty" }` |
| Duplicate email | 409 | `{ success: false, message: "Student with email X already exists" }` |
| Server error | 500 | `{ success: false, message: "Internal server error" }` |

---

## Key Design Patterns Used

1. **Layered Architecture** — Servlet → Service → DAO → Database (each layer has one job)
2. **DTO Pattern** — Separate objects for API boundary vs. database boundary
3. **Factory Method** — `StudentResponse.fromEntity()`, `ApiResponse.success()`, `ApiResponse.error()`
4. **Singleton** — `DatabaseConfig`, `JsonUtil` (expensive-to-create, reuse everywhere)
5. **Constructor Injection** — Dependencies passed via constructor, not created internally
6. **Chain of Responsibility** — Filter chain, each filter decides whether to pass or stop
7. **Exception Translation** — SQL exceptions → custom business exceptions → HTTP status codes

---

## Reusability Proof
The model, DAO, service, config, and exception layers were copied from Project 3.2 with ZERO logic changes — only package name changed. This is the payoff of layered architecture: the same business logic works behind a console app AND an HTTP API.
