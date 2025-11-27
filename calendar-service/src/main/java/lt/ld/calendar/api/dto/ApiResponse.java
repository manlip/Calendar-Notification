package lt.ld.calendar.api.dto;

import java.time.Instant;

public record ApiResponse<T>(
        Instant timestamp,
        boolean success,
        String message,
        String errorCode,
        T data) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(Instant.now(), true, message, null, data);
    }

    public static <T> ApiResponse<T> failure(String message) {
        return new ApiResponse<>(Instant.now(), false, message, null, null);
    }

    public static <T> ApiResponse<T> failure(String message, String errorCode) {
        return new ApiResponse<>(Instant.now(), false, message, errorCode, null);
    }
}
