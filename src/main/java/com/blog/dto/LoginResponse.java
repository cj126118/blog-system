package com.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "登录成功响应")
public class LoginResponse {

    @Schema(description = "JWT Token，后续请求需在 Header 中携带 Authorization: Bearer {token}", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "用户角色：USER / ADMIN", example = "ADMIN")
    private String role;
}
