package com.blog.service;

import com.blog.dto.CommentRequest;
import com.blog.entity.Blog;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.exception.BusinessException;
import com.blog.exception.ResourceNotFoundException;
import com.blog.repository.BlogRepository;
import com.blog.repository.CommentRepository;
import com.blog.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CommentServiceTest {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private BlogRepository blogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User user;
    private Blog blog;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        blogRepository.deleteAll();
        userRepository.deleteAll();

        user = userRepository.save(new User(
                "testuser", passwordEncoder.encode("123456"),
                "test@test.com", User.Role.USER));

        blog = blogRepository.save(new Blog("测试博客", "内容", user));
    }

    @Test
    void testCreateComment() {
        CommentRequest request = new CommentRequest();
        request.setContent("这是一条测试评论");

        Comment comment = commentService.create(blog.getId(), request, user.getId());

        assertNotNull(comment.getId());
        assertEquals("这是一条测试评论", comment.getContent());
        assertEquals(user.getId(), comment.getUser().getId());
        assertEquals(blog.getId(), comment.getBlog().getId());
    }

    @Test
    void testFindByBlogId() {
        // 创建两条评论
        commentRepository.save(new Comment("第一条评论", user, blog));
        commentRepository.save(new Comment("第二条评论", user, blog));

        List<Comment> comments = commentService.findByBlogId(blog.getId());

        assertEquals(2, comments.size());
        assertEquals("第一条评论", comments.get(0).getContent());
    }

    @Test
    void testDeleteCommentByOwner() {
        Comment comment = commentRepository.save(new Comment("待删除评论", user, blog));

        commentService.delete(comment.getId(), user.getId(), false);

        assertThrows(ResourceNotFoundException.class, () -> {
            commentRepository.findById(comment.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("评论", comment.getId()));
        });
    }

    @Test
    void testDeleteCommentByAdmin() {
        Comment comment = commentRepository.save(new Comment("待删除评论", user, blog));

        // admin 删除（模拟 adminId 和管理员身份）
        commentService.delete(comment.getId(), 999L, true);

        assertThrows(ResourceNotFoundException.class, () -> {
            commentRepository.findById(comment.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("评论", comment.getId()));
        });
    }

    @Test
    void testDeleteCommentByOtherUserShouldFail() {
        Comment comment = commentRepository.save(new Comment("待删除评论", user, blog));

        assertThrows(BusinessException.class, () -> {
            commentService.delete(comment.getId(), 999L, false);
        });
    }

    @Test
    void testCountByBlogId() {
        commentRepository.save(new Comment("评论1", user, blog));
        commentRepository.save(new Comment("评论2", user, blog));
        commentRepository.save(new Comment("评论3", user, blog));

        long count = commentService.countByBlogId(blog.getId());
        assertEquals(3, count);
    }
}
