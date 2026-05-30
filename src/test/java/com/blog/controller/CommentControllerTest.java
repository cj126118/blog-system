package com.blog.controller;

import com.blog.config.JwtAuthFilter;
import com.blog.config.JwtUtil;
import com.blog.dto.CommentRequest;
import com.blog.entity.Blog;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.exception.GlobalExceptionHandler;
import com.blog.service.CommentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = CommentController.class)
@Import({GlobalExceptionHandler.class})
@AutoConfigureMockMvc(addFilters = false)
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CommentService commentService;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private JwtUtil jwtUtil;

    private final UsernamePasswordAuthenticationToken userAuth =
            new UsernamePasswordAuthenticationToken(1L, null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void asUser() {
        SecurityContextHolder.getContext().setAuthentication(userAuth);
    }

    @Test
    void testListComments() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        Blog blog = new Blog();
        blog.setId(1L);

        Comment comment = new Comment("好文章！", user, blog);
        comment.setId(1L);

        when(commentService.findByBlogId(1L)).thenReturn(Arrays.asList(comment));

        mockMvc.perform(get("/api/blogs/1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].content").value("好文章！"));
    }

    @Test
    void testCreateComment() throws Exception {
        asUser();

        CommentRequest request = new CommentRequest();
        request.setContent("写得很棒！");

        User user = new User();
        user.setId(1L);

        Blog blog = new Blog();
        blog.setId(1L);

        Comment comment = new Comment("写得很棒！", user, blog);
        comment.setId(1L);

        when(commentService.create(anyLong(), any(CommentRequest.class), anyLong()))
                .thenReturn(comment);

        mockMvc.perform(post("/api/blogs/1/comments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("评论成功"));
    }

    @Test
    void testCreateCommentWithoutAuth() throws Exception {
        CommentRequest request = new CommentRequest();
        request.setContent("未登录评论");

        mockMvc.perform(post("/api/blogs/1/comments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testDeleteComment() throws Exception {
        asUser();
        doNothing().when(commentService).delete(anyLong(), anyLong(), anyBoolean());

        mockMvc.perform(delete("/api/comments/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("删除成功"));
    }
}
