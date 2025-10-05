package dev.gaurav.dark.common;

public record ApiError(
        String error,
        String message,
        String path
) {
    public static ApiError of(String error, String message, String path) {
        return new ApiError(error, message, path);
    }

    public static ApiError of(String message, String path) {
        return new ApiError("Server Error", message, path);
    }
}