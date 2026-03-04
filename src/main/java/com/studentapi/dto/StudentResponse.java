package com.studentapi.dto;
import com.studentapi.model.Student;
import java.time.LocalDateTime;
/**
 * What the API sends back to the client.
 * Controls exactly which fields are visible and in what format.
 *
 * The static factory method fromEntity() converts a Student entity
 * into a response DTO — keeping conversion logic in one place.
 */
public class StudentResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private int age;
    private LocalDateTime createdAt;
    // No-args constructor for Jackson serialization
    public StudentResponse() {
    }
    /**
     * Factory method — converts entity to response DTO.
     * This is the ONLY place that knows how to do this conversion.
     * If you later add/remove fields, you change it in ONE place.
     */
    public static StudentResponse fromEntity(Student student) {
        StudentResponse response = new StudentResponse();
        response.setId(student.getId());
        response.setFirstName(student.getFirstName());
        response.setLastName(student.getLastName());
        response.setEmail(student.getEmail());
        response.setAge(student.getAge());
        response.setCreatedAt(student.getCreatedAt());
        return response;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}