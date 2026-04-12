package com.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 面试问题生成请求DTO。
 *
 * @author Lion
 * @since V2.0
 */
@Data
public class InterviewQuestionsRequest {

    /** 简历JSON数据 */
    @NotBlank(message = "简历数据不能为空")
    private String resumeJson;

    /** 目标职位（可选，影响问题方向） */
    private String targetPosition;
}
