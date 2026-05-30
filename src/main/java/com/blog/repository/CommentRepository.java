package com.blog.repository;

import com.blog.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /** 查找某篇博客的所有评论，按时间升序 */
    List<Comment> findByBlogIdOrderByCreatedAtAsc(Long blogId);

    /** 统计某篇博客的评论数 */
    long countByBlogId(Long blogId);

    /** 查找某个用户的所有评论 */
    List<Comment> findByUserIdOrderByCreatedAtDesc(Long userId);
}
