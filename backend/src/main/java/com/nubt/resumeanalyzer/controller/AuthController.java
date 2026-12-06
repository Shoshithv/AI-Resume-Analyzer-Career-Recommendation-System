package com.nubt.resumeanalyzer.controller;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody Dtos.RegisterRequest request) {
        Long id = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("userId", id, "message", "Registration successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<Dtos.AuthResponse> login(@Valid @RequestBody Dtos.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /** JWT is stateless: the client deletes its token. The server just confirms. */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Logged out. Please discard your token."));
    }
}
