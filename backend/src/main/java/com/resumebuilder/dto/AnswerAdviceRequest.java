package com.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 回答建议请求DTO。
 *
 * @author Lion
 * @since V2.0
 */
@Data
public class AnswerAdviceRequest {

    /** 面试问题JSON（由 generateInterviewQuestions 接口返回） */
    @NotBlank(message = "面试问题数据不能为空")
    private String questionsJson;

    /** 简历JSON（可选，用于上下文） */
    private String resumeJson;
}
