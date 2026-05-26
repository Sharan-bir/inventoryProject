package com.Synergy.synergy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private Object error;   // <-- changed from String to Object
    private int status;     // <-- added status field

    // Success with data
    public static <T> ApiResponse<T> success(String message, T data, int status) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .status(status)
                .build();
    }

    // Success without data
    public static <T> ApiResponse<T> success(String message, int status) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .status(status)
                .build();
    }

    // Error with details
    public static <T> ApiResponse<T> error(String message, Object error, int status) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .error(error)
                .status(status)
                .build();
    }

    // Error without details
    public static <T> ApiResponse<T> error(String message, int status) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .status(status)
                .build();
    }
}
