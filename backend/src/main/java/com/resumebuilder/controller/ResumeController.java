package com.resumebuilder.controller;

import com.resumebuilder.dto.*;
import com.resumebuilder.security.JwtUserDetails;
import com.resumebuilder.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @GetMapping("/list")
    public ResponseEntity<List<ResumeResponse>> list(@AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(resumeService.listResumes(user.getUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResumeResponse> get(@AuthenticationPrincipal JwtUserDetails user,
                                              @PathVariable Long id) {
        return ResponseEntity.ok(resumeService.getResume(user.getUserId(), id));
    }

    @PostMapping
    public ResponseEntity<ResumeResponse> create(@AuthenticationPrincipal JwtUserDetails user,
                                                 @Valid @RequestBody ResumeRequest request) {
        return ResponseEntity.ok(resumeService.createResume(user.getUserId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResumeResponse> update(@AuthenticationPrincipal JwtUserDetails user,
                                                 @PathVariable Long id,
                                                 @Valid @RequestBody ResumeRequest request) {
        return ResponseEntity.ok(resumeService.updateResume(user.getUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal JwtUserDetails user,
                                       @PathVariable Long id) {
        resumeService.deleteResume(user.getUserId(), id);
        return ResponseEntity.ok().build();
    }
}
