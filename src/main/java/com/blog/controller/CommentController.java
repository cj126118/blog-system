package com.blog.controller;

import com.blog.dto.ApiResponse;
import com.blog.dto.CommentRequest;
import com.blog.entity.Comment;
import com.blog.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "评论管理", description = "博客评论的查询、添加与删除")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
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

    @GetMapping("/blogs/{blogId}/comments")
    @Operation(summary = "获取评论列表", description = "获取指定博客的所有评论（公开接口）")
    public ResponseEntity<ApiResponse<List<Comment>>> list(@PathVariable Long blogId) {
        List<Comment> comments = commentService.findByBlogId(blogId);
        return ResponseEntity.ok(ApiResponse.success(comments));
    }

    @PostMapping("/blogs/{blogId}/comments")
    @Operation(summary = "添加评论", description = "对指定博客发表评论（需要登录）")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<Comment>> create(
            @PathVariable Long blogId,
            @Valid @RequestBody CommentRequest request) {

        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Comment comment = commentService.create(blogId, request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("评论成功", comment));
    }

    @DeleteMapping("/comments/{id}")
    @Operation(summary = "删除评论", description = "删除指定评论（仅评论者或管理员可操作）")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id) {

        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        boolean isAdmin = isAdmin();
        commentService.delete(id, userId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
}
