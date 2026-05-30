package com.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "博客创建/更新请求参数")
public class BlogRequest {

    @NotBlank(message = "博客标题不能为空")
    @Size(max = 200, message = "博客标题不能超过 200 个字符")
    @Schema(description = "博客标题", example = "Spring Boot 入门指南", required = true)
    private String title;

    @NotBlank(message = "博客内容不能为空")
    @Schema(description = "博客内容", example = "本文将介绍如何使用 Spring Boot 快速搭建一个 Web 应用...", required = true)
    private String content;
}
