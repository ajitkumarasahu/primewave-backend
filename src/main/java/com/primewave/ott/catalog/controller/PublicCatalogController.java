package com.primewave.ott.catalog.controller;

import org.springframework.http.ResponseEntity;
import com.primewave.ott.catalog.dto.ContentResponse;
import com.primewave.ott.catalog.dto.GenreResponse;
import com.primewave.ott.catalog.dto.SeasonResponse;
import com.primewave.ott.catalog.entity.ContentType;
import com.primewave.ott.catalog.service.ContentService;
import com.primewave.ott.catalog.service.GenreService;
import com.primewave.ott.catalog.service.SeasonEpisodeService;
import com.primewave.ott.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST controller that exposes public (unauthenticated) endpoints for browsing the OTT catalog
@RestController
// Base path for all endpoints in this controller: /api/catalog/public
@RequestMapping("/api/catalog/public")
// Lombok annotation: generates a constructor with required (final) fields, enabling constructor-based dependency injection
@RequiredArgsConstructor
public class PublicCatalogController {

    // Service dependency for content-related operations (browsing, fetching by id, etc.)
    private final ContentService contentService;

    // Service dependency for genre-related operations
    private final GenreService genreService;
    
    // Service dependency for season/episode-related operations
    private final SeasonEpisodeService seasonEpisodeService;

    // Handles HTTP GET requests to fetch the list of all available genres (public-facing)
    @GetMapping("/genres")
    public ResponseEntity<ApiResponse<List<GenreResponse>>> getGenres() {
        // Delegates to GenreService to retrieve all genres, wraps result in a success ApiResponse (HTTP 200)
        return ResponseEntity.ok(ApiResponse.success("Genres fetched", genreService.getAll()));
    }

    // Handles HTTP GET requests to browse/search the catalog with optional filters and pagination
    // All filter parameters are optional; page/size have defaults for pagination
    @GetMapping("/browse")
    public ResponseEntity<ApiResponse<Page<ContentResponse>>> browse(
        // Optional filter by content type (e.g., MOVIE, SERIES)
        @RequestParam(required = false) ContentType type,
        // Optional filter by genre id
        @RequestParam(required = false) Long genreId,
        // Optional keyword for search/filtering (e.g., title match)
        @RequestParam(required = false) String keyword,
        // Zero-based page index, defaults to first page (0)
        @RequestParam(defaultValue = "0") int page,
        // Number of items per page, defaults to 20
        @RequestParam(defaultValue = "20") int size
    ) {
        // Builds a Pageable object from the requested page number and page size
        Pageable pageable = PageRequest.of(page, size);
        // Delegates to ContentService to fetch a filtered, paginated list of content
        Page<ContentResponse> result = contentService.browse(type, genreId, keyword, pageable);
        // Wraps the paginated result in a success ApiResponse (HTTP 200)
        return ResponseEntity.ok(ApiResponse.success("Catalog fetched", result));
    }

    // Handles HTTP GET requests to fetch a single published content item by its id
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContentResponse>> getById(@org.springframework.web.bind.annotation.PathVariable Long id) {
        // Delegates to ContentService to fetch only published content (public visibility), wraps in success ApiResponse (HTTP 200)
        return ResponseEntity.ok(ApiResponse.success("Content fetched", contentService.getPublishedById(id)));
    }

    // Handles HTTP GET requests to fetch all seasons belonging to a given content item (e.g., a series)
    @GetMapping("/{contentId}/seasons")
    public ResponseEntity<ApiResponse<List<SeasonResponse>>> getSeasons(@org.springframework.web.bind.annotation.PathVariable Long contentId) {
        // Delegates to SeasonEpisodeService to fetch all seasons for the given content id, wraps in success ApiResponse (HTTP 200)
        return ResponseEntity.ok(ApiResponse.success("Seasons fetched", seasonEpisodeService.getSeasonsForContent(contentId)));
    }
}