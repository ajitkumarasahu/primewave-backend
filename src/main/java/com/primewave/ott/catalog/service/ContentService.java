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

@Service
@RequiredArgsConstructor
public class ContentService {

    private final ContentRepository contentRepository;
    private final GenreRepository genreRepository;

    // ---------- ADMIN ----------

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

    public ContentResponse publish(Long id) {
        Content content = getContentOrThrow(id);
        content.setStatus(ContentStatus.PUBLISHED);
        return CatalogMapper.toContentResponse(contentRepository.save(content));
    }

    public ContentResponse archive(Long id) {
        Content content = getContentOrThrow(id);
        content.setStatus(ContentStatus.ARCHIVED);
        return CatalogMapper.toContentResponse(contentRepository.save(content));
    }

    public void delete(Long id) {
        Content content = getContentOrThrow(id);
        contentRepository.delete(content);
    }

    public ContentResponse getByIdAdmin(Long id) {
        return CatalogMapper.toContentResponse(getContentOrThrow(id));
    }

    // ---------- PUBLIC ----------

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

    public ContentResponse getPublishedById(Long id) {
        Content content = getContentOrThrow(id);
        if (content.getStatus() != ContentStatus.PUBLISHED) {
            throw new ResourceNotFoundException("Content not found: " + id);
        }
        return CatalogMapper.toContentResponse(content);
    }

    // ---------- helpers ----------

    private Content getContentOrThrow(Long id) {
        return contentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Content not found: " + id));          
    }

    private Set<Genre> resolveGenres(Set<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return new HashSet<>();
        }
        return genreIds.stream().map(gid -> genreRepository.findById(gid).orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + gid))).collect(Collectors.toSet());         
    }
}