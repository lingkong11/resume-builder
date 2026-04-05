package com.resumebuilder.service;

import com.resumebuilder.dto.ShareResponse;
import com.resumebuilder.entity.Resume;
import com.resumebuilder.entity.Share;
import com.resumebuilder.repository.ResumeRepository;
import com.resumebuilder.repository.ShareRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ShareService {

    private final ShareRepository shareRepository;
    private final ResumeRepository resumeRepository;
    private final String shareBaseUrl;

    public ShareService(ShareRepository shareRepository,
                        ResumeRepository resumeRepository,
                        @Value("${resume.share.base-url}") String shareBaseUrl) {
        this.shareRepository = shareRepository;
        this.resumeRepository = resumeRepository;
        this.shareBaseUrl = shareBaseUrl;
    }

    public ShareResponse createShare(Long userId, Long resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("简历不存在"));
        if (!resume.getUserId().equals(userId)) {
            throw new RuntimeException("无权分享此简历");
        }

        // 检查是否已有分享链接
        Share existing = shareRepository.findByResumeId(resumeId).orElse(null);
        if (existing != null && existing.getIsActive()) {
            return toResponse(existing);
        }

        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        Share share = Share.builder()
                .resumeId(resumeId)
                .token(token)
                .build();
        shareRepository.save(share);

        return toResponse(share);
    }

    public ShareResponse getShare(String token) {
        Share share = shareRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("分享链接不存在"));
        // 增加浏览次数
        share.setViewCount(share.getViewCount() + 1);
        shareRepository.save(share);
        return toResponse(share);
    }

    public void disableShare(Long userId, Long resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("简历不存在"));
        if (!resume.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此简历");
        }

        Share share = shareRepository.findByResumeId(resumeId).orElse(null);
        if (share != null) {
            share.setIsActive(false);
            shareRepository.save(share);
        }
    }

    private ShareResponse toResponse(Share share) {
        return ShareResponse.builder()
                .id(share.getId())
                .token(share.getToken())
                .shareUrl(shareBaseUrl + share.getToken())
                .viewCount(share.getViewCount())
                .isActive(share.getIsActive())
                .createdAt(share.getCreatedAt())
                .build();
    }
}
