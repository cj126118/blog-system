package com.blog.repository;

import com.blog.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {

    /** 分页查询所有博客，置顶的排在前面 */
    @Query("SELECT b FROM Blog b ORDER BY b.pinned DESC, b.createdAt DESC")
    Page<Blog> findAllOrderByPinnedAndCreatedAt(Pageable pageable);

    /** 查找某个用户的所有博客 */
    Page<Blog> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /** 获取所有置顶的博客 */
    List<Blog> findByPinnedTrueOrderByCreatedAtDesc();
}
