package dev.gaurav.dark.common;

public record ApiError(
        String error,
        String errorDescription,
        String path
) {
    public static ApiError of(String error, String errorDescription, String path) {
        return new ApiError(error, errorDescription, path);
    }

    public static ApiError of(String errorDescription, String path) {
        return new ApiError("Server Error", errorDescription, path);
    }
}