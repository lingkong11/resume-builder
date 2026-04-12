package com.resumebuilder.controller;

import com.resumebuilder.entity.Resume;
import com.resumebuilder.repository.ResumeRepository;
import com.resumebuilder.security.JwtUserDetails;
import com.resumebuilder.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 简历附件（PDF）文件控制器。
 * 
 * <p>职责：
 * <ul>
 *   <li>PDF 上传至 MinIO</li>
 *   <li>生成预签名预览 URL（内嵌浏览器）</li>
 *   <li>生成预签名下载 URL</li>
 * </ul>
 * 
 * @author Lion
 * @since V2.0
 */
@Slf4j
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 每个简历附件的最大文件大小：10 MB */
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final FileStorageService fileStorageService;
    private final ResumeRepository resumeRepository;

    public FileController(FileStorageService fileStorageService, ResumeRepository resumeRepository) {
        this.fileStorageService = fileStorageService;
        this.resumeRepository = resumeRepository;
    }

    // ================================================================
    // 上传
    // ================================================================

    /**
     * 上传简历 PDF 到 MinIO。
     * 
     * <p>与简历创建或更新绑定：
     * <ul>
     *   <li>新建简历时：先上传 PDF 获取 objectName，再创建简历记录</li>
     *   <li>更新简历时：传入 resumeId 直接覆盖对应文件</li>
     * </ul>
     * 
     * @param resumeId （可选）关联的简历ID，不传则仅上传文件
     * @param file    PDF 文件，限制 10MB
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadPdf(
            @AuthenticationPrincipal JwtUserDetails user,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "resumeId", required = false) Long resumeId) {

        // 1. 文件校验
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "请选择文件"
            ));
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.contains("pdf")) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "仅支持 PDF 格式"
            ));
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "文件大小不能超过 10MB"
            ));
        }

        // 2. 确定 resumeId（未传时使用占位 0，生成路径后再更新简历）
        Long targetResumeId = resumeId != null ? resumeId : 0L;

        // 3. 上传至 MinIO
        String objectName = fileStorageService.uploadResumePdf(file, user.getUserId(), targetResumeId);

        log.info("[FileController] 上传成功，用户={}, resumeId={}, object={}",
                user.getUsername(), resumeId, objectName);

        // 4. 生成预览 URL（默认30分钟有效期）
        String previewUrl = fileStorageService.generatePreviewUrl(objectName);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "objectName", objectName,
                "previewUrl", previewUrl,
                "fileName", file.getOriginalFilename(),
                "fileSize", file.getSize()
        ));
    }

    // ================================================================
    // 预览 & 下载
    // ================================================================

    /**
     * 获取简历 PDF 的预览 URL。
     * 浏览器直接打开可内嵌预览 PDF。
     */
    @GetMapping("/{resumeId}/preview")
    public ResponseEntity<?> preview(
            @AuthenticationPrincipal JwtUserDetails user,
            @PathVariable Long resumeId) {

        String previewUrl = getFileUrl(user.getUserId(), resumeId, "preview");
        return ResponseEntity.ok(Map.of(
                "success", true,
                "previewUrl", previewUrl
        ));
    }

    /**
     * 获取简历 PDF 的下载 URL。
     * 触发浏览器下载，而非内嵌预览。
     */
    @GetMapping("/{resumeId}/download")
    public ResponseEntity<?> download(
            @AuthenticationPrincipal JwtUserDetails user,
            @PathVariable Long resumeId) {

        // 获取简历标题作为下载文件名
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("简历不存在"));

        if (!resume.getUserId().equals(user.getUserId())) {
            throw new RuntimeException("无权访问此简历");
        }

        String objectName = fileStorageService.buildObjectName(user.getUserId(), resumeId, "original.pdf");
        String fileName = resume.getTitle() + ".pdf";
        String downloadUrl = fileStorageService.generateDownloadUrl(objectName, fileName);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "downloadUrl", downloadUrl,
                "fileName", fileName
        ));
    }

    // ================================================================
    // 私有方法
    // ================================================================

    /**
     * 封装预览/下载 URL 获取逻辑，统一鉴权检查。
     */
    private String getFileUrl(Long userId, Long resumeId, String mode) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("简历不存在"));

        if (!resume.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问此简历的附件");
        }

        String objectName = fileStorageService.buildObjectName(userId, resumeId, "original.pdf");

        if ("preview".equals(mode)) {
            return fileStorageService.generatePreviewUrl(objectName);
        } else {
            return fileStorageService.generateDownloadUrl(objectName, resume.getTitle() + ".pdf");
        }
    }
}
