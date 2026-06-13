package com.example.common.api;

public record ApiResponse<T>(String message, T data) {
}
