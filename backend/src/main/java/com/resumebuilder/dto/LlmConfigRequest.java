package com.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * LLM配置更新请求DTO。
 *
 * @author Lion
 * @since V2.0
 */
@Data
public class LlmConfigRequest {

    /** 要切换的Provider类型：openai / deepseek / mock */
    @NotBlank(message = "Provider类型不能为空")
    private String provider;

    /** 可选：指定模型名称 */
    private String model;
}
