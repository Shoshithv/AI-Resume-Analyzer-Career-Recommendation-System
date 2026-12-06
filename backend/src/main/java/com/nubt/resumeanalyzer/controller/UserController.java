package com.nubt.resumeanalyzer.controller;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<Dtos.ProfileResponse> profile(Principal principal) {
        return ResponseEntity.ok(userService.getProfile(principal.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<Dtos.ProfileResponse> update(@Valid @RequestBody Dtos.ProfileUpdateRequest request,
                                                       Principal principal) {
        return ResponseEntity.ok(userService.updateProfile(principal.getName(), request));
    }
}
