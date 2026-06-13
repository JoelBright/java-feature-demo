package com.example.authservice.controller;

import com.example.authservice.dto.AuthRequest;
import com.example.authservice.dto.AuthResponse;
import com.example.authservice.dto.RegisterRequest;
import com.example.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final Map<String, String> users = new ConcurrentHashMap<>();

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        users.put(request.email(), request.password());
        return new ApiResponse<>("Registered user", new AuthResponse(
                request.email(),
                "BUYER",
                "jwt-demo-" + UUID.randomUUID()
        ));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        String password = users.get(request.email());
        if (password == null || !password.equals(request.password())) {
            return new ApiResponse<>("Invalid credentials", null);
        }
        return new ApiResponse<>("Login successful", new AuthResponse(
                request.email(),
                "BUYER",
                "jwt-demo-" + UUID.randomUUID()
        ));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, String>> me(@RequestHeader(name = "Authorization", required = false) String authHeader) {
        return new ApiResponse<>("Current principal", Map.of(
                "token", authHeader == null ? "anonymous" : authHeader,
                "role", "BUYER"
        ));
    }
}
