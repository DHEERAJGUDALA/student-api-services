package com.studentapi.dto;
/**
 * What the client sends when creating or updating a student.
 * Notice: NO id, NO timestamps. The client has no business setting those.
 */
public class CreateStudentRequest {
    private String firstName;
    private String lastName;
    private String email;
    private int age;
    // No-args constructor — Jackson needs this to deserialize JSON
    public CreateStudentRequest() {
    }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
}