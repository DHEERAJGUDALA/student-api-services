package com.studentapi.util;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
/**
 * Singleton ObjectMapper configuration.
 *
 * ObjectMapper is thread-safe and expensive to create — create once, reuse everywhere.
 * In Spring, this is auto-configured. Here we do it manually.
 */
public class JsonUtil {
    private static final ObjectMapper objectMapper;
    static {
        objectMapper = new ObjectMapper();
        // Register the JavaTimeModule so Jackson knows how to handle
        // LocalDateTime, LocalDate, etc. Without this, you'd get an error
        // like "no serializer found for class java.time.LocalDateTime"
        objectMapper.registerModule(new JavaTimeModule());
        // Write dates as "2026-03-04T20:30:00" instead of [2026, 3, 4, 20, 30, 0]
        // By default Jackson writes dates as arrays — this is almost never what you want
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}