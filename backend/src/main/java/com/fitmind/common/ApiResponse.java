package com.fitmind.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ApiResponse<T> {

    private final boolean success;
    private final T data;
    private final String message;

    @JsonCreator
    public ApiResponse(
            @JsonProperty("success") boolean success,
            @JsonProperty("data") T data,
            @JsonProperty("message") String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    @JsonProperty("success")
    public boolean success() { return success; }

    @JsonProperty("data")
    public T data() { return data; }

    @JsonProperty("message")
    public String message() { return message; }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, "ok");
    }

    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, null, message);
    }
}
