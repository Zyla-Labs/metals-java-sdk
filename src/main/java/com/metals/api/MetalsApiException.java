package com.metals.api;

public class MetalsApiException extends RuntimeException {
    private final Integer statusCode;
    private final Object errorCode;
    private final Object raw;

    public MetalsApiException(String message) {
        this(message, null, null, null);
    }

    public MetalsApiException(String message, Integer statusCode, Object errorCode, Object raw) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
        this.raw = raw;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public Object getErrorCode() {
        return errorCode;
    }

    public Object getRaw() {
        return raw;
    }
}
