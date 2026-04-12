package com.resumebuilder.controller;

import com.resumebuilder.dto.ResumeResponse;
import com.resumebuilder.dto.ShareResponse;
import com.resumebuilder.entity.Resume;
import com.resumebuilder.entity.Share;
import com.resumebuilder.repository.ResumeRepository;
import com.resumebuilder.repository.ShareRepository;
import com.resumebuilder.security.JwtUserDetails;
import com.resumebuilder.service.ShareService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ShareController {

    private final ShareService shareService;
    private final ShareRepository shareRepository;
    private final ResumeRepository resumeRepository;

    public ShareController(ShareService shareService,
                           ShareRepository shareRepository,
                           ResumeRepository resumeRepository) {
        this.shareService = shareService;
        this.shareRepository = shareRepository;
        this.resumeRepository = resumeRepository;
    }

    @PostMapping("/resume/{resumeId}/share")
    public ResponseEntity<ShareResponse> createShare(@AuthenticationPrincipal JwtUserDetails user,
                                                     @PathVariable Long resumeId) {
        return ResponseEntity.ok(shareService.createShare(user.getUserId(), resumeId));
    }

    @GetMapping("/share/{token}")
    public ResponseEntity<ResumeResponse> getSharedResume(@PathVariable String token) {
        Share share = shareRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("分享链接不存在"));
        if (!share.getIsActive()) {
            throw new RuntimeException("分享链接已失效");
        }
        Resume resume = resumeRepository.findById(share.getResumeId())
                .orElseThrow(() -> new RuntimeException("简历不存在"));

        return ResponseEntity.ok(ResumeResponse.builder()
                .id(resume.getId())
                .title(resume.getTitle())
                .dataJson(resume.getDataJson())
                .templateName(resume.getTemplateName())
                .themeColor(resume.getThemeColor())
                .originalFileUrl(resume.getOriginalFileUrl())
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt())
                .build());
    }
}
