package com.nubt.resumeanalyzer.controller;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.service.JobRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-roles")
@RequiredArgsConstructor
public class JobRoleController {
    private final JobRoleService jobRoleService;

    @GetMapping
    public ResponseEntity<List<Dtos.JobRoleResponse>> list() {
        return ResponseEntity.ok(jobRoleService.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dtos.JobRoleResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(jobRoleService.get(id));
    }
}
