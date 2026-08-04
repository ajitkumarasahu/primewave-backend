package com.primewave.ott.catalog.controller;

import com.primewave.ott.catalog.dto.GenreRequest;
import com.primewave.ott.catalog.dto.GenreResponse;
import com.primewave.ott.catalog.service.GenreService;
import com.primewave.ott.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST controller that exposes admin-only endpoints for managing Genre entities (CRUD operations)
@RestController
// Base path for all endpoints in this controller: /api/admin/genres

@RequestMapping("/api/admin/genres")
// Lombok annotation: generates a constructor with required (final) fields, enabling constructor-based dependency injection

@RequiredArgsConstructor
public class AdminGenreController {

    // Service layer dependency that contains the actual business logic for genre operations
    private final GenreService genreService;

    /**
     * Creates a new genre.
     *
     * @param request The genre creation request payload, validated with @Valid.
     * @return {@code 201 CREATED} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} with the created genre details.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<GenreResponse>> create(@Valid @RequestBody GenreRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Genre created Successfully", genreService.create(request)));        
    }

    /**
     * Retrieves all genres.
     *
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                        {@link ApiResponse} with the list of genres.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<GenreResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Genres fetched Successfully", genreService.getAll()));
    }

    /**
     * Updates an existing genre.
     *
     * @param id The ID of the genre to update.
     * @param request The genre update request payload, validated with @Valid.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                        {@link ApiResponse} with the updated genre details.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GenreResponse>> update(@PathVariable Long id, @Valid @RequestBody GenreRequest request) {
        // Calls the service to update the genre with the given id, then returns the updated genre wrapped in a success ApiResponse (HTTP 200)
        return ResponseEntity.ok(ApiResponse.success("Genre updated Successfully", genreService.update(id, request)));
    }

    /**
     * Deletes a genre by ID.
     *
     * @param id The ID of the genre to delete.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                        {@link ApiResponse} indicating successful deletion of the genre.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        genreService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Genre deleted Successfully", null));
    }
}