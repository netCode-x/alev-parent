package org.alev.erop.repository;

import org.alev.erop.entity.PostEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<PostEntity, Long>,
        JpaSpecificationExecutor<PostEntity> {

    // ===== 前台（公开接口） =====

    @EntityGraph(attributePaths = {"tags", "category", "author"})
    Optional<PostEntity> findBySlugAndStatus(String slug, String status);

    Optional<PostEntity> findBySlug(String slug);

    @EntityGraph(attributePaths = {"tags", "category", "author"})
    @Query("""
            select p from PostEntity p
            where p.status = 'PUBLISHED'
            order by p.featured desc, p.publishedAt desc
            """)
    List<PostEntity> findAuthorPicks(Pageable pageable);

    @Query(value = """
            select id from posts
            where status = 'PUBLISHED'
            order by rand()
            limit :limit
            """, nativeQuery = true)
    List<Long> findRandomPublishedIds(@Param("limit") int limit);

    @EntityGraph(attributePaths = {"tags", "category", "author"})
    List<PostEntity> findByIdIn(Collection<Long> ids);

    @Transactional
    @Modifying
    @Query("""
            update PostEntity p
            set p.views = p.views + 1
            where p.slug = :slug and p.status = 'PUBLISHED'
            """)
    int incrementViews(@Param("slug") String slug);

    @Transactional
    @Modifying
    @Query("""
            update PostEntity p
            set p.commentCount = p.commentCount + 1
            where p.id = :postId
            """)
    int incrementCommentCount(@Param("postId") Long postId);

    // ===== 标签统计：数据库聚合 =====

    @Query("""
            select t.name, count(p.id)
            from PostEntity p
            join p.tags t
            where p.status = 'PUBLISHED'
            group by t.name
            """)
    List<Object[]> countPublishedByTagName();

    // ===== 后台（带 authorId / 权限校验） =====

    @EntityGraph(attributePaths = {"tags", "category", "author"})
    Optional<PostEntity> findByIdAndAuthorId(Long id, Long authorId);

    // 修复：WithRelations 不能走派生查询，必须显式 @Query
    @EntityGraph(attributePaths = {"tags", "category", "author"})
    @Query("select p from PostEntity p where p.id = :id")
    Optional<PostEntity> findByIdWithRelations(@Param("id") Long id);

    @EntityGraph(attributePaths = {"tags", "category", "author"})
    List<PostEntity> findAllByAuthorId(Long authorId, Pageable pageable);

    boolean existsBySlugAndIdNot(String slug, Long id);
}