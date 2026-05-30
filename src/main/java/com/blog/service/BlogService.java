package com.blog.service;

import com.blog.dto.BlogRequest;
import com.blog.entity.Blog;
import com.blog.entity.User;
import com.blog.exception.BusinessException;
import com.blog.exception.ResourceNotFoundException;
import com.blog.repository.BlogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BlogService {

    private final BlogRepository blogRepository;
    private final UserService userService;

    public BlogService(BlogRepository blogRepository, UserService userService) {
        this.blogRepository = blogRepository;
        this.userService = userService;
    }

    /**
     * 分页查询所有博客（置顶优先）
     */
    public Page<Blog> findAll(Pageable pageable) {
        return blogRepository.findAllOrderByPinnedAndCreatedAt(pageable);
    }

    /**
     * 根据 ID 查询博客详情
     */
    public Blog findById(Long id) {
        return blogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("博客", id));
    }

    /**
     * 发布博客
     */
    @Transactional
    public Blog create(BlogRequest request, Long userId) {
        User user = userService.findById(userId);
        Blog blog = new Blog(request.getTitle(), request.getContent(), user);
        return blogRepository.save(blog);
    }

    /**
     * 更新博客（仅作者和管理员可操作）
     */
    @Transactional
    public Blog update(Long id, BlogRequest request, Long currentUserId, boolean isAdmin) {
        Blog blog = findById(id);

        // 权限检查：非作者且非管理员则拒绝
        if (!blog.getUser().getId().equals(currentUserId) && !isAdmin) {
            throw new BusinessException(403, "无权编辑此博客");
        }

        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        return blogRepository.save(blog);
    }

    /**
     * 删除博客（仅作者和管理员可操作）
     */
    @Transactional
    public void delete(Long id, Long currentUserId, boolean isAdmin) {
        Blog blog = findById(id);

        // 权限检查
        if (!blog.getUser().getId().equals(currentUserId) && !isAdmin) {
            throw new BusinessException(403, "无权删除此博客");
        }

        blogRepository.delete(blog);
    }

    /**
     * 置顶/取消置顶博客（仅管理员可操作）
     */
    @Transactional
    public Blog togglePin(Long id, Long currentUserId, boolean isAdmin) {
        if (!isAdmin) {
            throw new BusinessException(403, "仅管理员可置顶博客");
        }

        Blog blog = findById(id);
        blog.setPinned(!blog.isPinned());
        return blogRepository.save(blog);
    }

    /**
     * 查询某个用户的所有博客
     */
    public Page<Blog> findByUserId(Long userId, Pageable pageable) {
        return blogRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
}
