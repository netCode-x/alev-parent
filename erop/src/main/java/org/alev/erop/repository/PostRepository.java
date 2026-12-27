package org.alev.erop.repository;

import org.alev.erop.entity.PostEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<PostEntity, Long>,
        JpaSpecificationExecutor<PostEntity> {

    Optional<PostEntity> findBySlugAndStatus(String slug, String status);

    Optional<PostEntity> findBySlug(String slug);

    @EntityGraph(attributePaths = "tags")
    List<PostEntity> findByStatus(String status);

    @Query("""
            select p from PostEntity p
            where p.status = 'PUBLISHED'
            order by p.readingTime desc
            """)
    List<PostEntity> findAuthorPicks(Pageable pageable);

    @Query(value = """
            select * from posts
            where status = 'PUBLISHED'
            order by rand()
            limit :limit
            """, nativeQuery = true)
    List<PostEntity> findRandomPicks(@Param("limit") int limit);

    @Modifying
    @Query("""
            update PostEntity p
            set p.views = p.views + 1
            where p.slug = :slug and p.status = 'PUBLISHED'
            """)
    int incrementViews(@Param("slug") String slug);

    @Modifying
    @Query("""
            update PostEntity p
            set p.commentCount = p.commentCount + 1
            where p.id = :postId
            """)
    int incrementCommentCount(@Param("postId") Long postId);
}