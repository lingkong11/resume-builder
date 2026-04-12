package com.resumebuilder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeResponse {
    private Long id;
    private String title;
    private String dataJson;
    private String templateName;
    private String themeColor;
    /** MinIO 对象路径，前端据此拼接预览/下载 URL */
    private String originalFileUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
