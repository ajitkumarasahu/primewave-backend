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

    // Handles HTTP POST requests to create a new genre
    // @Valid triggers bean validation on the incoming request body (GenreRequest)
    // @RequestBody binds the JSON request payload to the GenreRequest object
    @PostMapping
    public ResponseEntity<ApiResponse<GenreResponse>> create(@Valid @RequestBody GenreRequest request) {
        // Calls the service to create the genre, then wraps the result in a standard ApiResponse
        // Returns HTTP 201 (CREATED) status along with a success message and the created genre data
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Genre created Successfully", genreService.create(request)));        
    }

    // Handles HTTP GET requests to fetch the list of all genres
    @GetMapping
    public ResponseEntity<ApiResponse<List<GenreResponse>>> getAll() {
        // Calls the service to retrieve all genres and returns them wrapped in a success ApiResponse with HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Genres fetched Successfully", genreService.getAll()));
    }

    // Handles HTTP PUT requests to update an existing genre identified by its path variable "id"
    // @Valid triggers validation on the request body; @RequestBody maps JSON payload to GenreRequest
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GenreResponse>> update(@PathVariable Long id, @Valid @RequestBody GenreRequest request) {
        // Calls the service to update the genre with the given id, then returns the updated genre wrapped in a success ApiResponse (HTTP 200)
        return ResponseEntity.ok(ApiResponse.success("Genre updated Successfully", genreService.update(id, request)));
    }

    // Handles HTTP DELETE requests to remove a genre identified by its path variable "id"
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        // Calls the service to delete the genre by id
        genreService.delete(id);
        // Returns a success ApiResponse with no data payload (null), confirming the deletion (HTTP 200)
        return ResponseEntity.ok(ApiResponse.success("Genre deleted Successfully", null));
    }
}