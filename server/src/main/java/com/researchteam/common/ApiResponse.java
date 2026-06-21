package com.researchteam.common;

import java.time.Instant;

public record ApiResponse<T>(String code, String message, T data, String traceId, Instant timestamp) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>("OK", "操作成功", data, TraceIds.current(), Instant.now());
    }
    public static ApiResponse<Void> error(String code, String message) {
        return new ApiResponse<>(code, message, null, TraceIds.current(), Instant.now());
    }
}

