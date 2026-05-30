package com.blog.service;

import com.blog.dto.BlogRequest;
import com.blog.entity.Blog;
import com.blog.entity.User;
import com.blog.exception.BusinessException;
import com.blog.exception.ResourceNotFoundException;
import com.blog.repository.BlogRepository;
import com.blog.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.blog.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BlogServiceTest {

    @Autowired
    private BlogService blogService;

    @Autowired
    private BlogRepository blogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User admin;
    private User normalUser;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        blogRepository.deleteAll();
        userRepository.deleteAll();

        admin = userRepository.save(new User(
                "admin", passwordEncoder.encode("admin123"),
                "admin@test.com", User.Role.ADMIN));

        normalUser = userRepository.save(new User(
                "testuser", passwordEncoder.encode("123456"),
                "testuser@test.com", User.Role.USER));
    }

    @Test
    void testCreateBlog() {
        BlogRequest request = new BlogRequest();
        request.setTitle("测试博客标题");
        request.setContent("测试博客内容");

        Blog blog = blogService.create(request, normalUser.getId());

        assertNotNull(blog.getId());
        assertEquals("测试博客标题", blog.getTitle());
        assertEquals(normalUser.getId(), blog.getUser().getId());
        assertFalse(blog.isPinned());
    }

    @Test
    void testFindAllWithPinnedFirst() {
        // 创建一篇置顶博客
        Blog pinnedBlog = blogRepository.save(new Blog("置顶文章", "内容", admin));
        pinnedBlog.setPinned(true);
        blogRepository.save(pinnedBlog);

        // 创建一篇普通博客
        blogRepository.save(new Blog("普通文章", "内容", normalUser));

        Page<Blog> result = blogService.findAll(PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
        // 置顶的应该在第一个
        assertTrue(result.getContent().get(0).isPinned());
    }

    @Test
    void testUpdateBlogByAuthor() {
        Blog blog = blogRepository.save(new Blog("原标题", "原内容", normalUser));
        Long blogId = blog.getId();

        BlogRequest request = new BlogRequest();
        request.setTitle("新标题");
        request.setContent("新内容");

        Blog updated = blogService.update(blogId, request, normalUser.getId(), false);

        assertEquals("新标题", updated.getTitle());
        assertEquals("新内容", updated.getContent());
    }

    @Test
    void testUpdateBlogByAdmin() {
        Blog blog = blogRepository.save(new Blog("原标题", "原内容", normalUser));
        Long blogId = blog.getId();

        BlogRequest request = new BlogRequest();
        request.setTitle("管理员修改的标题");
        request.setContent("管理员修改的内容");

        // admin 更新普通用户的博客（isAdmin = true）
        Blog updated = blogService.update(blogId, request, admin.getId(), true);

        assertEquals("管理员修改的标题", updated.getTitle());
    }

    @Test
    void testUpdateBlogByOtherUserShouldFail() {
        // 创建另一个用户
        User otherUser = userRepository.save(new User(
                "other", passwordEncoder.encode("123456"),
                "other@test.com", User.Role.USER));

        Blog blog = blogRepository.save(new Blog("原标题", "原内容", normalUser));

        BlogRequest request = new BlogRequest();
        request.setTitle("新标题");
        request.setContent("新内容");

        assertThrows(BusinessException.class, () -> {
            blogService.update(blog.getId(), request, otherUser.getId(), false);
        });
    }

    @Test
    void testDeleteBlogByAuthor() {
        Blog blog = blogRepository.save(new Blog("待删除", "内容", normalUser));
        Long blogId = blog.getId();

        blogService.delete(blogId, normalUser.getId(), false);

        assertThrows(ResourceNotFoundException.class, () -> {
            blogService.findById(blogId);
        });
    }

    @Test
    void testTogglePinByAdmin() {
        Blog blog = blogRepository.save(new Blog("测试文章", "内容", normalUser));

        // 置顶
        Blog pinned = blogService.togglePin(blog.getId(), admin.getId(), true);
        assertTrue(pinned.isPinned());

        // 取消置顶
        Blog unpinned = blogService.togglePin(blog.getId(), admin.getId(), true);
        assertFalse(unpinned.isPinned());
    }

    @Test
    void testTogglePinByNonAdminShouldFail() {
        Blog blog = blogRepository.save(new Blog("测试文章", "内容", normalUser));

        assertThrows(BusinessException.class, () -> {
            blogService.togglePin(blog.getId(), normalUser.getId(), false);
        });
    }

    @Test
    void testFindByIdNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> {
            blogService.findById(99999L);
        });
    }
}
