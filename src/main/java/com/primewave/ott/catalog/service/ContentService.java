package com.primewave.ott.catalog.service;

import com.primewave.ott.catalog.dto.ContentRequest;
import com.primewave.ott.catalog.dto.ContentResponse;
import com.primewave.ott.catalog.entity.Content;
import com.primewave.ott.catalog.entity.ContentStatus;
import com.primewave.ott.catalog.entity.ContentType;
import com.primewave.ott.catalog.entity.Genre;
import com.primewave.ott.catalog.mapper.CatalogMapper;
import com.primewave.ott.catalog.repository.ContentRepository;
import com.primewave.ott.catalog.repository.GenreRepository;
import com.primewave.ott.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class for managing content-related operations.
 */
@Service
@RequiredArgsConstructor
public class ContentService {

    /**
     * Repository for accessing content data.
     * call methods on this repository to perform CRUD operations on Content entities.
     * object of this class is injected via constructor injection, thanks to the @RequiredArgsConstructor annotation.
     */
    private final ContentRepository contentRepository;
    private final GenreRepository genreRepository;

    // ---------- ADMIN ----------

    /**
     * Creates a new content entry based on the provided request data.
     *
     * @param request the ContentRequest containing the details of the content to be created
     * @return the created ContentResponse DTO
     */
    public ContentResponse create(ContentRequest request) {
        Content content = Content.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .type(request.getType())
            .releaseYear(request.getReleaseYear())
            .posterUrl(request.getPosterUrl())
            .backdropUrl(request.getBackdropUrl())
            .trailerUrl(request.getTrailerUrl())
            .ageRating(request.getAgeRating())
            .status(ContentStatus.DRAFT)
            .genres(resolveGenres(request.getGenreIds()))
            .build();

        return CatalogMapper.toContentResponse(contentRepository.save(content));
    }

    /**
     * Updates an existing content entry with the provided request data.
     *
     * @param id      the ID of the content to be updated
     * @param request the ContentRequest containing the updated details of the content
     * @return the updated ContentResponse DTO
     */
    public ContentResponse update(Long id, ContentRequest request) {
        Content content = getContentOrThrow(id);

        content.setTitle(request.getTitle());
        content.setDescription(request.getDescription());
        content.setType(request.getType());
        content.setReleaseYear(request.getReleaseYear());
        content.setPosterUrl(request.getPosterUrl());
        content.setBackdropUrl(request.getBackdropUrl());
        content.setTrailerUrl(request.getTrailerUrl());
        content.setAgeRating(request.getAgeRating());
        content.setGenres(resolveGenres(request.getGenreIds()));

        return CatalogMapper.toContentResponse(contentRepository.save(content));
    }

    /**
     * Publishes the content with the specified ID, changing its status to PUBLISHED.
     *
     * @param id the ID of the content to be published
     * @return the published ContentResponse DTO
     */
    public ContentResponse publish(Long id) {
        Content content = getContentOrThrow(id);
        content.setStatus(ContentStatus.PUBLISHED);
        return CatalogMapper.toContentResponse(contentRepository.save(content));
    }

    /**
     * Archives the content with the specified ID, changing its status to ARCHIVED.
     *
     * @param id the ID of the content to be archived
     * @return the archived ContentResponse DTO
     */
    public ContentResponse archive(Long id) {
        Content content = getContentOrThrow(id);
        content.setStatus(ContentStatus.ARCHIVED);
        return CatalogMapper.toContentResponse(contentRepository.save(content));
    }

    /**
     * Deletes the content with the specified ID from the repository.
     *
     * @param id the ID of the content to be deleted
     */
    public void delete(Long id) {
        Content content = getContentOrThrow(id);
        contentRepository.delete(content);
    }

    /**
     * Retrieves the content with the specified ID for administrative purposes.
     *
     * @param id the ID of the content to retrieve
     * @return the ContentResponse DTO of the retrieved content
     */
    public ContentResponse getByIdAdmin(Long id) {
        return CatalogMapper.toContentResponse(getContentOrThrow(id));
    }

    // ---------- PUBLIC ----------
    /**
     * Browses content based on the provided filters and pagination information.
     *
     * @param type     the type of content to filter by (optional)
     * @param genreId  the ID of the genre to filter by (optional)
     * @param keyword  the keyword to search for in the title (optional)
     * @param pageable the pagination information
     * @return a page of ContentResponse DTOs matching the specified filters
     */
    public Page<ContentResponse> browse(ContentType type, Long genreId, String keyword, Pageable pageable) {
        Page<Content> page;

        if (keyword != null && !keyword.isBlank()) {
            page = contentRepository.searchByTitle(ContentStatus.PUBLISHED, keyword, pageable);
        } else if (genreId != null) {
            page = contentRepository.findByStatusAndGenreId(ContentStatus.PUBLISHED, genreId, pageable);
        } else if (type != null) {
            page = contentRepository.findByStatusAndType(ContentStatus.PUBLISHED, type, pageable);
        } else {
            page = contentRepository.findByStatus(ContentStatus.PUBLISHED, pageable);
        }

        return page.map(CatalogMapper::toContentResponse);
    }

    /**
     * Retrieves the published content with the specified ID.
     *
     * @param id the ID of the content to retrieve
     * @return the ContentResponse DTO of the retrieved published content
     * @throws ResourceNotFoundException if the content is not found or is not published
     */
    public ContentResponse getPublishedById(Long id) {
        Content content = getContentOrThrow(id);
        if (content.getStatus() != ContentStatus.PUBLISHED) {
            throw new ResourceNotFoundException("Content not found: " + id);
        }
        return CatalogMapper.toContentResponse(content);
    }

    // ---------- helpers ----------

    /**
     * Retrieves the content with the specified ID or throws a ResourceNotFoundException if not found.
     *
     * @param id the ID of the content to retrieve
     * @return the Content entity with the specified ID
     * @throws ResourceNotFoundException if the content is not found
     */
    private Content getContentOrThrow(Long id) {
        return contentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Content not found: " + id));          
    }

    /**
     * Resolves a set of genre IDs to a set of Genre entities.
     *
     * @param genreIds the set of genre IDs to resolve
     * @return a set of Genre entities corresponding to the provided IDs
     * @throws ResourceNotFoundException if any of the genre IDs do not correspond to an existing Genre
     */
    private Set<Genre> resolveGenres(Set<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return new HashSet<>();
        }
        return genreIds.stream().map(gid -> genreRepository.findById(gid).orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + gid))).collect(Collectors.toSet());         
    }
}