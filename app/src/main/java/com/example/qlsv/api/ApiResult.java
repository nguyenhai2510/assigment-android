package com.example.qlsv.api;

/** Exactly one of data or error is meaningful. */
public final class ApiResult<T> {
    public final T data;
    public final ApiError error;

    private ApiResult(T data, ApiError error) {
        this.data = data;
        this.error = error;
    }

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(data, null);
    }

    public static <T> ApiResult<T> failure(ApiError error) {
        return new ApiResult<>(null, error);
    }

    public boolean isSuccess() {
        return error == null;
    }
}
