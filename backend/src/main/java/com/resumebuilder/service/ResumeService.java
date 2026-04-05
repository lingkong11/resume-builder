package com.resumebuilder.service;

import com.resumebuilder.dto.*;
import com.resumebuilder.entity.Resume;
import com.resumebuilder.repository.ResumeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;

    public ResumeService(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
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
                .build();
        resumeRepository.save(resume);
        return toResponse(resume);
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
        resumeRepository.save(resume);
        return toResponse(resume);
    }

    public void deleteResume(Long userId, Long id) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("简历不存在"));
        if (!resume.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此简历");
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
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }
}
