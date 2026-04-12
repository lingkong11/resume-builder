package com.resumebuilder.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.UUID;

/**
 * 本地文件系统存储服务（替代 MinIO 的轻量方案）。
 * 
 * <p>存储路径：{storage.local.basedir}/resumes/{userId}/{resumeId}/original.pdf
 * <p>适用于：开发环境、小规模部署、单机服务
 * 
 * <p>若需切换至 MinIO：
 * <ol>
 *   <li>下载 MinIO Windows 版：https://dl.min.io/server/minio/release/windows-amd64/minio.exe</li>
 *   <li>启动 MinIO 后，将 application.yml 中 storage.type 改为 minio</li>
 *   <li>配置 minio.* 相关属性</li>
 * </ol>
 * 
 * @author Lion
 * @since V2.0
 */
@Slf4j
@Service
public class LocalFileStorageService {

    /** 文件存储根目录（application.yml 配置） */
    private final Path baseDir;

    public LocalFileStorageService(
            @Value("${storage.local.basedir:./uploads}") String basedir) {
        this.baseDir = Paths.get(basedir).toAbsolutePath().normalize();
        // 初始化目录
        try {
            Files.createDirectories(baseDir);
            log.info("[LocalFileStorage] 初始化完成，存储路径: {}", this.baseDir);
        } catch (IOException e) {
            throw new RuntimeException("无法创建文件存储目录: " + this.baseDir, e);
        }
    }

    // ================================================================
    // 公共 API（与 FileStorageService 接口兼容）
    // ================================================================

    /**
     * 上传简历 PDF 到本地存储。
     *
     * @param file     MultipartFile
     * @param userId   用户ID（路径隔离）
     * @param resumeId 简历ID
     * @return 对象路径（相对路径，如 resumes/1/100/original.pdf）
     */
    public String uploadResumePdf(MultipartFile file, Long userId, Long resumeId) {
        String objectName = buildObjectName(userId, resumeId, "original.pdf");
        Path targetPath = baseDir.resolve(objectName);

        try {
            // 确保目录存在
            Files.createDirectories(targetPath.getParent());

            // 写入文件
            file.transferTo(targetPath.toFile());
            log.info("[LocalFileStorage] 上传成功: {}, size={}", objectName, file.getSize());
            return objectName;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + objectName, e);
        }
    }

    /**
     * 生成预览 URL（直接返回文件路径，前端通过 nginx 代理或后端接口访问）。
     * 生产环境建议配置 nginx 静态资源映射：
     * <pre>location /uploads/ { alias /path/to/uploads/; }</pre>
     */
    public String generatePreviewUrl(String objectName) {
        // 开发环境：直接返回文件相对路径，由前端 /api/file/{resumeId}/preview 代理
        // 预览 URL 仅用于标识，实际由 FileController.getFileAsBytes() 流式返回
        return "/api/file/object/" + objectName;
    }

    /**
     * 生成下载 URL（与预览相同，Content-Disposition 决定是预览还是下载）。
     */
    public String generateDownloadUrl(String objectName, String fileName) {
        return generatePreviewUrl(objectName);
    }

    /**
     * 删除简历 PDF 文件。
     */
    public void deleteResumePdf(Long userId, Long resumeId) {
        String objectName = buildObjectName(userId, resumeId, "original.pdf");
        Path targetPath = baseDir.resolve(objectName);
        try {
            if (Files.deleteIfExists(targetPath)) {
                log.info("[LocalFileStorage] 删除文件: {}", objectName);
            }
        } catch (IOException e) {
            log.warn("[LocalFileStorage] 删除文件失败（忽略）: {}, error={}", objectName, e.getMessage());
        }
    }

    /**
     * 构建对象路径。
     */
    public String buildObjectName(Long userId, Long resumeId, String filename) {
        return String.format("resumes/%d/%d/%s", userId, resumeId, filename);
    }

    /**
     * 读取文件内容（字节数组）。
     * 用于 FileController 流式返回文件给前端。
     */
    public byte[] readFileBytes(String objectName) {
        Path targetPath = baseDir.resolve(objectName);
        try {
            return Files.readAllBytes(targetPath);
        } catch (IOException e) {
            throw new RuntimeException("文件不存在或读取失败: " + objectName, e);
        }
    }

    /**
     * 检查文件是否存在。
     */
    public boolean exists(String objectName) {
        return Files.exists(baseDir.resolve(objectName));
    }
}
