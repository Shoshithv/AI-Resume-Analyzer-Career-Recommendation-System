package com.nubt.resumeanalyzer.service;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.entity.Role;
import com.nubt.resumeanalyzer.entity.User;
import com.nubt.resumeanalyzer.exception.ApiException;
import com.nubt.resumeanalyzer.repository.UserRepository;
import com.nubt.resumeanalyzer.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public Long register(Dtos.RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(r.password()));
        u.setRole(Role.USER);
        return userRepository.save(u).getId();
    }

    public Dtos.AuthResponse login(Dtos.LoginRequest r) {
        String email = r.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, r.password()));
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new Dtos.AuthResponse(jwtService.generateToken(email, u.getRole().name()), u.getId(), u.getRole().name());
    }
}
