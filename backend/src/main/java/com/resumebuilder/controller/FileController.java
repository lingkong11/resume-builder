package com.resumebuilder.controller;

import com.resumebuilder.entity.Resume;
import com.resumebuilder.repository.ResumeRepository;
import com.resumebuilder.security.JwtUserDetails;
import com.resumebuilder.service.LocalFileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 简历附件（PDF）文件控制器。
 * 
 * <p>支持两种存储后端（通过 application.yml 配置）：
 * <ul>
 *   <li>local（默认）：本地文件系统，无需安装额外服务，适合开发/单机部署</li>
 *   <li>minio：对象存储，需启动 MinIO 服务，适合生产/分布式部署</li>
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

    private final LocalFileStorageService localFileStorageService;
    private final ResumeRepository resumeRepository;

    public FileController(LocalFileStorageService localFileStorageService,
                         ResumeRepository resumeRepository) {
        this.localFileStorageService = localFileStorageService;
        this.resumeRepository = resumeRepository;
    }

    // ================================================================
    // 上传
    // ================================================================

    /**
     * 上传简历 PDF 到本地存储。
     * 
     * @param resumeId （可选）关联的简历ID，不传则仅上传文件
     * @param file     PDF 文件，限制 10MB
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

        // 3. 上传到本地存储
        String objectName = localFileStorageService.uploadResumePdf(
                file, user.getUserId(), targetResumeId);

        log.info("[FileController] 上传成功，用户={}, resumeId={}, object={}",
                user.getUsername(), resumeId, objectName);

        // 4. 返回结果（预览 URL 指向本接口的 /object/{objectName}）
        return ResponseEntity.ok(Map.of(
                "success", true,
                "objectName", objectName,
                "previewUrl", "/api/file/object/" + objectName,
                "fileName", file.getOriginalFilename(),
                "fileSize", file.getSize()
        ));
    }

    // ================================================================
    // 预览 & 下载（流式返回本地文件）
    // ================================================================

    /**
     * 流式获取 PDF 文件（预览用）。
     * 前端的 iframe src 指向此端点即可预览。
     */
    @GetMapping("/{resumeId}/preview")
    public ResponseEntity<byte[]> previewPdf(
            @AuthenticationPrincipal JwtUserDetails user,
            @PathVariable Long resumeId) {
        return serveFile(user.getUserId(), resumeId, null, true);
    }

    /**
     * 流式获取 PDF 文件（下载用）。
     * Content-Disposition 设为 attachment，浏览器触发下载。
     */
    @GetMapping("/{resumeId}/download")
    public ResponseEntity<byte[]> downloadPdf(
            @AuthenticationPrincipal JwtUserDetails user,
            @PathVariable Long resumeId) {
        return serveFile(user.getUserId(), resumeId, null, false);
    }

    /**
     * 直接访问本地存储的文件（内部路由，供预览/下载复用）。
     */
    @GetMapping("/object/**")
    public ResponseEntity<byte[]> serveRawFile(HttpServletRequest request) {
        // 从请求路径中提取 objectName
        String requestUri = request.getRequestURI();
        // /api/file/object/resumes/1/100/original.pdf
        String objectName = requestUri.replaceFirst("/api/file/object/", "");
        try {
            byte[] data = localFileStorageService.readFileBytes(objectName);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.inline()
                    .filename("preview.pdf", java.nio.charset.StandardCharsets.UTF_8)
                    .build());
            headers.setContentLength(data.length);
            return new ResponseEntity<>(data, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.warn("[FileController] 文件不存在: {}", objectName);
            return ResponseEntity.notFound().build();
        }
    }

    // ================================================================
    // 私有方法
    // ================================================================

    /**
     * 鉴权 + 读取本地文件，流式返回。
     */
    private ResponseEntity<byte[]> serveFile(Long userId, Long resumeId,
                                              String fileName, boolean inline) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("简历不存在"));

        if (!resume.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问此简历的附件");
        }

        String objectName = localFileStorageService.buildObjectName(
                userId, resumeId, "original.pdf");

        if (!localFileStorageService.exists(objectName)) {
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] data = localFileStorageService.readFileBytes(objectName);
            String displayName = (fileName != null ? fileName : resume.getTitle()) + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentLength(data.length);

            if (inline) {
                headers.setContentDisposition(ContentDisposition.inline()
                        .filename(displayName, java.nio.charset.StandardCharsets.UTF_8)
                        .build());
            } else {
                headers.setContentDisposition(ContentDisposition.attachment()
                        .filename(displayName, java.nio.charset.StandardCharsets.UTF_8)
                        .build());
            }

            return new ResponseEntity<>(data, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("[FileController] 文件读取失败: {}", objectName, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
