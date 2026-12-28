package org.alev.erop.repository;

import org.alev.erop.entity.CommentEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    @Query("""
            select c from CommentEntity c
            join fetch c.post p
            where c.status = 'APPROVED' and p.status = 'PUBLISHED'
            order by c.createdAt desc
            """)
    List<CommentEntity> findLatestApproved(Pageable pageable);
}