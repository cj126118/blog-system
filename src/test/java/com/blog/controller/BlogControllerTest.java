package com.blog.controller;

import com.blog.config.JwtAuthFilter;
import com.blog.config.JwtUtil;
import com.blog.dto.BlogRequest;
import com.blog.entity.Blog;
import com.blog.entity.User;
import com.blog.exception.GlobalExceptionHandler;
import com.blog.service.BlogService;
import com.blog.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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

@WebMvcTest(value = BlogController.class)
@Import({GlobalExceptionHandler.class})
@AutoConfigureMockMvc(addFilters = false)
class BlogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BlogService blogService;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private JwtUtil jwtUtil;

    private final UsernamePasswordAuthenticationToken userAuth =
            new UsernamePasswordAuthenticationToken(1L, null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));

    private final UsernamePasswordAuthenticationToken adminAuth =
            new UsernamePasswordAuthenticationToken(1L, null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));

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

    private void asAdmin() {
        SecurityContextHolder.getContext().setAuthentication(adminAuth);
    }

    @Test
    void testListBlogs() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        Blog blog = new Blog("测试标题", "测试内容", user);
        blog.setId(1L);

        Page<Blog> page = new PageImpl<>(Arrays.asList(blog), PageRequest.of(0, 10), 1);

        when(blogService.findAll(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/blogs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].title").value("测试标题"));
    }

    @Test
    void testGetBlogDetail() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        Blog blog = new Blog("博客详情", "内容详情", user);
        blog.setId(1L);

        when(blogService.findById(1L)).thenReturn(blog);

        mockMvc.perform(get("/api/blogs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("博客详情"));
    }

    @Test
    void testCreateBlog() throws Exception {
        asUser();

        BlogRequest request = new BlogRequest();
        request.setTitle("新博客");
        request.setContent("新内容");

        User user = new User();
        user.setId(1L);

        Blog blog = new Blog("新博客", "新内容", user);
        blog.setId(1L);

        when(blogService.create(any(BlogRequest.class), anyLong())).thenReturn(blog);

        mockMvc.perform(post("/api/blogs")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("发布成功"));
    }

    @Test
    void testCreateBlogWithoutAuth() throws Exception {
        BlogRequest request = new BlogRequest();
        request.setTitle("新博客");
        request.setContent("新内容");

        mockMvc.perform(post("/api/blogs")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUpdateBlog() throws Exception {
        asUser();

        BlogRequest request = new BlogRequest();
        request.setTitle("更新标题");
        request.setContent("更新内容");

        User user = new User();
        user.setId(1L);

        Blog blog = new Blog("更新标题", "更新内容", user);
        blog.setId(1L);

        when(blogService.update(anyLong(), any(BlogRequest.class), anyLong(), anyBoolean()))
                .thenReturn(blog);

        mockMvc.perform(put("/api/blogs/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("更新标题"));
    }

    @Test
    void testDeleteBlog() throws Exception {
        asUser();
        doNothing().when(blogService).delete(anyLong(), anyLong(), anyBoolean());

        mockMvc.perform(delete("/api/blogs/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    void testTogglePinByAdmin() throws Exception {
        asAdmin();

        User user = new User();
        user.setId(1L);

        Blog blog = new Blog("测试", "内容", user);
        blog.setId(1L);
        blog.setPinned(true);

        when(blogService.togglePin(anyLong(), anyLong(), anyBoolean())).thenReturn(blog);

        mockMvc.perform(put("/api/blogs/1/pin")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("已置顶"));
    }

    @Test
    void testListBlogsWithPagination() throws Exception {
        mockMvc.perform(get("/api/blogs")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk());
    }
}
