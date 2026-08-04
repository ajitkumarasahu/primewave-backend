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

    /**
     * Finds a page of Content entities by their status.
     *
     * @param status   the status of the content to filter by
     * @param pageable the pagination information
     * @return a page of Content entities matching the specified status
     */
    Page<Content> findByStatus(ContentStatus status, Pageable pageable);

    /**
     * Finds a page of Content entities by their status and type.
     *
     * @param status   the status of the content to filter by
     * @param type     the type of the content to filter by
     * @param pageable the pagination information
     * @return a page of Content entities matching the specified status and type
     */
    Page<Content> findByStatusAndType(ContentStatus status, ContentType type, Pageable pageable);

    /**
     * Finds a page of Content entities by their status and genre ID.
     *
     * @param status   the status of the content to filter by
     * @param genreId  the ID of the genre to filter by
     * @param pageable the pagination information
     * @return a page of Content entities matching the specified status and genre ID
     */
    @Query("SELECT c FROM Content c JOIN c.genres g WHERE c.status = :status AND g.id = :genreId")
    Page<Content> findByStatusAndGenreId(@Param("status") ContentStatus status,@Param("genreId") Long genreId,Pageable pageable);
      
    /**
     * Searches for Content entities by their status and a keyword in the title.
     *
     * @param status   the status of the content to filter by
     * @param keyword  the keyword to search for in the title
     * @param pageable the pagination information
     * @return a page of Content entities matching the specified status and containing the keyword in the title
     */
    @Query("SELECT c FROM Content c WHERE c.status = :status AND LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Content> searchByTitle(@Param("status") ContentStatus status,@Param("keyword") String keyword,Pageable pageable);
                                                           
}