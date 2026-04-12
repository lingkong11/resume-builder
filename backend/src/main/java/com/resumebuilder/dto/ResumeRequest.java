package com.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResumeRequest {
    @NotBlank(message = "标题不能为空")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "简历数据不能为空")
    private String dataJson;

    private String templateName;
    private String themeColor;

    /** MinIO 对象路径，由 /api/file/upload 接口上传后返回，再传给创建/更新简历接口 */
    private String originalFileUrl;
}
