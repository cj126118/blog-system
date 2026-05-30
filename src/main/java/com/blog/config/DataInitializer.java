package com.blog.config;

import com.blog.entity.Blog;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.repository.BlogRepository;
import com.blog.repository.CommentRepository;
import com.blog.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器：项目启动时自动创建默认账号和模拟数据
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final BlogRepository blogRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           BlogRepository blogRepository,
                           CommentRepository commentRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.blogRepository = blogRepository;
        this.commentRepository = commentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 如果已有数据则跳过初始化
        if (userRepository.count() > 0) {
            log.info("数据库已有数据，跳过初始化");
            return;
        }

        log.info("开始初始化数据...");

        // ========== 创建用户 ==========
        User admin = new User("admin", passwordEncoder.encode("admin123"),
                "admin@blog.com", User.Role.ADMIN);
        userRepository.save(admin);
        log.info("创建管理员账号: admin / admin123");

        User zhangsan = new User("zhangsan", passwordEncoder.encode("123456"),
                "zhangsan@example.com", User.Role.USER);
        userRepository.save(zhangsan);
        log.info("创建普通用户: zhangsan / 123456");

        User lisi = new User("lisi", passwordEncoder.encode("123456"),
                "lisi@example.com", User.Role.USER);
        userRepository.save(lisi);
        log.info("创建普通用户: lisi / 123456");

        // ========== 创建博客 ==========
        Blog blog1 = new Blog(
                "Spring Boot 入门指南",
                "Spring Boot 是当前 Java 后端开发最流行的框架之一，本教程将带你从零开始构建第一个 Spring Boot 应用。\n\n" +
                "## 环境要求\n- JDK 17+\n- Maven 3.6+\n- IntelliJ IDEA 或 VS Code\n\n" +
                "## 创建项目\n使用 Spring Initializr 快速生成项目骨架...",
                admin
        );
        blog1.setPinned(true); // 置顶
        blogRepository.save(blog1);

        Blog blog2 = new Blog(
                "MySQL 索引优化实战",
                "合理的索引设计是数据库性能优化的关键。本文总结了几种常见的索引优化场景。\n\n" +
                "## 联合索引\n- 最左前缀原则\n- 索引下推\n\n" +
                "## 覆盖索引\n避免回表查询可以大幅提升查询性能...",
                admin
        );
        blogRepository.save(blog2);

        Blog blog3 = new Blog(
                "我的技术学习路线",
                "作为一名 Java 开发者，我整理了自己的学习路线和经验分享。\n\n" +
                "## 基础阶段\n- Java 基础语法\n- 数据结构和算法\n- 计算机网络\n\n" +
                "## 框架阶段\n- Spring Boot\n- MyBatis\n- Spring Cloud...",
                zhangsan
        );
        blogRepository.save(blog3);

        log.info("创建了 3 篇模拟博客");

        // ========== 创建评论 ==========
        commentRepository.save(new Comment("非常实用的教程，已收藏！", zhangsan, blog1));
        commentRepository.save(new Comment("讲得很清晰，期待后续内容", lisi, blog1));
        commentRepository.save(new Comment("索引优化那部分很有启发", zhangsan, blog2));
        commentRepository.save(new Comment("同款学习路线，加油！", lisi, blog3));
        commentRepository.save(new Comment("管理员置顶的文章确实质量高", zhangsan, blog1));

        log.info("创建了 5 条模拟评论");
        log.info("数据初始化完成！");
    }
}
