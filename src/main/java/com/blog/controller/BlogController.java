package com.blog.controller;

import com.blog.dto.ApiResponse;
import com.blog.dto.BlogRequest;
import com.blog.entity.Blog;
import com.blog.service.BlogService;
import com.blog.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blogs")
@Tag(name = "博客管理", description = "博客的增删改查与置顶操作")
public class BlogController {

    private final BlogService blogService;
    private final UserService userService;

    public BlogController(BlogService blogService, UserService userService) {
        this.blogService = blogService;
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "获取博客列表", description = "分页查询所有博客，置顶的排在前面（公开接口）")
    public ResponseEntity<ApiResponse<Page<Blog>>> list(
            @Parameter(description = "页码（从0开始）") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int size) {

        PageRequest pageable = PageRequest.of(page, size);
        Page<Blog> blogPage = blogService.findAll(pageable);

        return ResponseEntity.ok(ApiResponse.success(blogPage));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取博客详情", description = "根据 ID 获取博客详细信息，包含评论列表（公开接口）")
    public ResponseEntity<ApiResponse<Blog>> detail(@PathVariable Long id) {
        Blog blog = blogService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(blog));
    }

    @PostMapping
    @Operation(summary = "发布博客", description = "登录用户发布新博客（需要登录）")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<Blog>> create(
            @Valid @RequestBody BlogRequest request) {

        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Blog blog = blogService.create(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("发布成功", blog));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新博客", description = "编辑博客内容（仅作者或管理员可操作）")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<Blog>> update(
            @PathVariable Long id,
            @Valid @RequestBody BlogRequest request) {

        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        boolean isAdmin = isAdmin();
        Blog blog = blogService.update(id, request, userId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("更新成功", blog));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除博客", description = "删除指定博客（仅作者或管理员可操作）")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id) {

        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        boolean isAdmin = isAdmin();
        blogService.delete(id, userId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    @PutMapping("/{id}/pin")
    @Operation(summary = "置顶/取消置顶", description = "切换博客的置顶状态（仅管理员可操作）")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<Blog>> togglePin(
            @PathVariable Long id) {

        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        boolean isAdmin = isAdmin();
        Blog blog = blogService.togglePin(id, userId, isAdmin);

        String message = blog.isPinned() ? "已置顶" : "已取消置顶";
        return ResponseEntity.ok(ApiResponse.success(message, blog));
    }

    /**
     * 从 SecurityContextHolder 获取当前用户 ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return (Long) authentication.getPrincipal();
    }

    /**
     * 判断当前用户是否为管理员
     */
    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
    }
}
