package com.studentapi.dto;
/**
 * Generic API response envelope.
 * Every endpoint returns this wrapper, providing a consistent contract.
 *
 * T is the type of data — could be StudentResponse, List<StudentResponse>, or null.
 *
 * In Spring, you'd wrap this in ResponseEntity<ApiResponse<T>> to also control
 * the HTTP status code declaratively.
 */
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private String message;
    // Private constructor — force use of factory methods
    private ApiResponse() {
    }
    /** Success response with data */
    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.data = data;
        response.message = null;
        return response;
    }
    /** Error response with message */
    public static <T> ApiResponse<T> error(String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.data = null;
        response.message = message;
        return response;
    }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}