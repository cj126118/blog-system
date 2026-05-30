package com.blog.service;

import com.blog.dto.CommentRequest;
import com.blog.entity.Blog;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.exception.BusinessException;
import com.blog.exception.ResourceNotFoundException;
import com.blog.repository.CommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final BlogService blogService;
    private final UserService userService;

    public CommentService(CommentRepository commentRepository,
                          BlogService blogService,
                          UserService userService) {
        this.commentRepository = commentRepository;
        this.blogService = blogService;
        this.userService = userService;
    }

    /**
     * 获取某篇博客的所有评论
     */
    public List<Comment> findByBlogId(Long blogId) {
        // 确认博客存在
        blogService.findById(blogId);
        return commentRepository.findByBlogIdOrderByCreatedAtAsc(blogId);
    }

    /**
     * 添加评论
     */
    @Transactional
    public Comment create(Long blogId, CommentRequest request, Long userId) {
        Blog blog = blogService.findById(blogId);
        User user = userService.findById(userId);

        Comment comment = new Comment(request.getContent(), user, blog);
        return commentRepository.save(comment);
    }

    /**
     * 删除评论（仅评论者和管理员可操作）
     */
    @Transactional
    public void delete(Long commentId, Long currentUserId, boolean isAdmin) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("评论", commentId));

        // 权限检查
        if (!comment.getUser().getId().equals(currentUserId) && !isAdmin) {
            throw new BusinessException(403, "无权删除此评论");
        }

        commentRepository.delete(comment);
    }

    /**
     * 统计某篇博客的评论数
     */
    public long countByBlogId(Long blogId) {
        return commentRepository.countByBlogId(blogId);
    }
}
