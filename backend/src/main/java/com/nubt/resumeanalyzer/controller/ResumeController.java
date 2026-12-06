package com.nubt.resumeanalyzer.controller;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {
    private final ResumeService resumeService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Dtos.ResumeDetail> upload(@RequestParam("file") MultipartFile file, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.upload(principal.getName(), file));
    }

    @GetMapping
    public ResponseEntity<List<Dtos.ResumeSummary>> list(Principal principal) {
        return ResponseEntity.ok(resumeService.list(principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dtos.ResumeDetail> get(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(resumeService.get(principal.getName(), id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id, Principal principal) {
        resumeService.delete(principal.getName(), id);
        return ResponseEntity.ok(Map.of("message", "Resume deleted"));
    }
}
