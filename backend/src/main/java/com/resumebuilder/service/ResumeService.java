package com.resumebuilder.service;

import com.resumebuilder.dto.*;
import com.resumebuilder.entity.Resume;
import com.resumebuilder.repository.ResumeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final FileStorageService fileStorageService;

    public ResumeService(ResumeRepository resumeRepository, FileStorageService fileStorageService) {
        this.resumeRepository = resumeRepository;
        this.fileStorageService = fileStorageService;
    }

    public List<ResumeResponse> listResumes(Long userId) {
        return resumeRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ResumeResponse getResume(Long userId, Long id) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("简历不存在"));
        if (!resume.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问此简历");
        }
        return toResponse(resume);
    }

    public ResumeResponse createResume(Long userId, ResumeRequest request) {
        Resume resume = Resume.builder()
                .userId(userId)
                .title(request.getTitle())
                .dataJson(request.getDataJson())
                .templateName(request.getTemplateName() != null ? request.getTemplateName() : "standard")
                .themeColor(request.getThemeColor() != null ? request.getThemeColor() : "blue")
                .originalFileUrl(request.getOriginalFileUrl())
                .build();
        // 使用save()的返回值（JPA会填充ID）
        Resume saved = resumeRepository.save(resume);
        return toResponse(saved);
    }

    public ResumeResponse updateResume(Long userId, Long id, ResumeRequest request) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("简历不存在"));
        if (!resume.getUserId().equals(userId)) {
            throw new RuntimeException("无权修改此简历");
        }

        resume.setTitle(request.getTitle());
        resume.setDataJson(request.getDataJson());
        if (request.getTemplateName() != null) {
            resume.setTemplateName(request.getTemplateName());
        }
        if (request.getThemeColor() != null) {
            resume.setThemeColor(request.getThemeColor());
        }
        if (request.getOriginalFileUrl() != null) {
            resume.setOriginalFileUrl(request.getOriginalFileUrl());
        }
        resumeRepository.save(resume);
        return toResponse(resume);
    }

    public void deleteResume(Long userId, Long id) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("简历不存在"));
        if (!resume.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此简历");
        }
        // 删除 MinIO 中的原始 PDF 文件（若存在）
        if (resume.getOriginalFileUrl() != null && !resume.getOriginalFileUrl().isBlank()) {
            try {
                fileStorageService.deleteResumePdf(userId, id);
            } catch (Exception e) {
                // 文件不存在或删除失败，不阻塞简历删除
                log.warn("[ResumeService] 删除MinIO文件失败，忽略: {}", e.getMessage());
            }
        }
        resumeRepository.delete(resume);
    }

    private ResumeResponse toResponse(Resume resume) {
        return ResumeResponse.builder()
                .id(resume.getId())
                .title(resume.getTitle())
                .dataJson(resume.getDataJson())
                .templateName(resume.getTemplateName())
                .themeColor(resume.getThemeColor())
                .originalFileUrl(resume.getOriginalFileUrl())
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }
}
