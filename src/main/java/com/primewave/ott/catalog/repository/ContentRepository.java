package com.primewave.ott.catalog.repository;

import com.primewave.ott.catalog.entity.Content;
import com.primewave.ott.catalog.entity.ContentStatus;
import com.primewave.ott.catalog.entity.ContentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContentRepository extends JpaRepository<Content, Long> {

    Page<Content> findByStatus(ContentStatus status, Pageable pageable);

    Page<Content> findByStatusAndType(ContentStatus status, ContentType type, Pageable pageable);

    @Query("SELECT c FROM Content c JOIN c.genres g WHERE c.status = :status AND g.id = :genreId")
    Page<Content> findByStatusAndGenreId(@Param("status") ContentStatus status,@Param("genreId") Long genreId,Pageable pageable);
                                          
    @Query("SELECT c FROM Content c WHERE c.status = :status AND LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Content> searchByTitle(@Param("status") ContentStatus status,@Param("keyword") String keyword,Pageable pageable);
                                                           
}