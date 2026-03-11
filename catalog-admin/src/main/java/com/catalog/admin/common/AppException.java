package com.catalog.admin.common;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException {

    private final int statusCode;
    private final String errorCode;

    public AppException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = null;
    }

    public AppException(int statusCode, String message, String errorCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public AppException(int statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.errorCode = null;
    }

    public static AppException badRequest(String message) {
        return new AppException(400, message, "BAD_REQUEST");
    }

    public static AppException unauthorized(String message) {
        return new AppException(401, message, "UNAUTHORIZED");
    }

    public static AppException forbidden(String message) {
        return new AppException(403, message, "FORBIDDEN");
    }

    public static AppException notFound(String message) {
        return new AppException(404, message, "NOT_FOUND");
    }

    public static AppException conflict(String message) {
        return new AppException(409, message, "CONFLICT");
    }

    public static AppException internal(String message) {
        return new AppException(500, message, "INTERNAL_ERROR");
    }
}
