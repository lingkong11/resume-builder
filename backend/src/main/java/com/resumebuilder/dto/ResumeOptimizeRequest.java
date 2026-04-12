package com.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 简历优化请求DTO。
 *
 * @author Lion
 * @since V2.0
 */
@Data
public class ResumeOptimizeRequest {

    /** 简历JSON数据 */
    @NotBlank(message = "简历数据不能为空")
    private String resumeJson;

    /** 目标职位（可选，用于针对性优化） */
    private String targetPosition;
}
