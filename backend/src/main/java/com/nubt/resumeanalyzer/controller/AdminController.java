package com.nubt.resumeanalyzer.controller;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.service.JobRoleService;
import com.nubt.resumeanalyzer.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final JobRoleService jobRoleService;

    @GetMapping("/users")
    public ResponseEntity<List<Dtos.ProfileResponse>> users() {
        return ResponseEntity.ok(userService.listAll());
    }

    @PostMapping("/job-roles")
    public ResponseEntity<Dtos.JobRoleResponse> addJobRole(@Valid @RequestBody Dtos.JobRoleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobRoleService.create(request));
    }
}
