package com.primewave.ott.catalog.controller;

//useed for admin content management (CRUD operations, publish/archive, seasons & episodes management)
//This import section includes necessary classes and annotations for the controller to function properly, including request and response DTOs, services, and Spring framework components.
import com.primewave.ott.catalog.dto.*;
import com.primewave.ott.catalog.service.ContentService;
import com.primewave.ott.catalog.service.SeasonEpisodeService;
import com.primewave.ott.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AdminContentController handles administrative operations related to content management.
 * It provides endpoints for creating, updating, retrieving, publishing, archiving, and deleting content,
 * as well as managing seasons and episodes for series-type content.
 */

//RestController annotation indicates that this class is a RESTful controller, and its methods will handle HTTP requests and return JSON responses.
@RestController

// All endpoints in this controller are prefixed with /api/admin/content
@RequestMapping("/api/admin/content")

// Lombok annotation to generate a constructor with required arguments (final fields)
@RequiredArgsConstructor

//The AdminContentController class provides endpoints for managing 
// content, including creating, updating, retrieving, publishing, archiving, and deleting content, 
// as well as managing seasons and episodes for series-type content.
public class AdminContentController {

    /**
     * Constructor for AdminContentController.
     * @param contentService The service for managing content.
     * @param seasonEpisodeService The service for managing seasons and episodes.
     */
    private final ContentService contentService;
    private final SeasonEpisodeService seasonEpisodeService;

    // ---------- ADMIN CONTENT MANAGEMENT ----------
    /**
     * Creates new content.
     *
     * @param request The content creation request payload, validated with @Valid.
     * @return {@code 201 CREATED} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} with the created content details.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ContentResponse>> create(@Valid @RequestBody ContentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Content created Successfully", contentService.create(request)));      
    }

    /**
     * Updates existing content by ID.
     *
     * @param id The ID of the content to update.
     * @param request The content update request payload, validated with @Valid.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} with the updated content details.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ContentResponse>> update(@PathVariable Long id, @Valid @RequestBody ContentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Content updated Successfully", contentService.update(id, request)));
    }

    /**
     * Retrieves content by ID.
     *
     * @param id The ID of the content to retrieve.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} with the content details.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContentResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Content fetched Successfully", contentService.getByIdAdmin(id)));
    }

    /**
     * Publishes content by ID.
     *
     * @param id The ID of the content to publish.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} with the published content details.
     */
    @PatchMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<ContentResponse>> publish(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Content published Successfully", contentService.publish(id)));
    }

    /**
     * Archives content by ID.
     *
     * @param id The ID of the content to archive.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} with the archived content details.
     */
    @PatchMapping("/{id}/archive")
    public ResponseEntity<ApiResponse<ContentResponse>> archive(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Content archived Successfully", contentService.archive(id)));
    }

    /**
     * Deletes content by ID.
     *
     * @param id The ID of the content to delete.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} indicating successful deletion.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        contentService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Content deleted Successfully", null));
    }

    // ---- Seasons & Episodes (for SERIES type content) ----

    /**
     * Adds a new season to a specific content item.
     *
     * @param contentId The ID of the content to which the season will be added.
     * @param request The season creation request payload, validated with @Valid.
     * @return {@code 201 CREATED} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} with the created season details.
     */
    @PostMapping("/{contentId}/seasons")
    public ResponseEntity<ApiResponse<SeasonResponse>> addSeason(@PathVariable Long contentId, @Valid @RequestBody SeasonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Season added Successfully", seasonEpisodeService.addSeason(contentId, request)));
    }

    /**
     * Retrieves all seasons for a specific content item.
     *
     * @param contentId The ID of the content for which to retrieve seasons.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                        {@link ApiResponse} with the list of seasons.
     */
    @GetMapping("/{contentId}/seasons")
    public ResponseEntity<ApiResponse<List<SeasonResponse>>> getSeasons(@PathVariable Long contentId) {
        return ResponseEntity.ok(ApiResponse.success("Seasons fetched Successfully", seasonEpisodeService.getSeasonsForContent(contentId)));
    }

    /**
     * Adds a new episode to a specific season.
     *
     * @param seasonId The ID of the season to which the episode will be added.
     * @param request The episode creation request payload, validated with @Valid.
     * @return {@code 201 CREATED} {@link ResponseEntity} containing an 
     *                             {@link ApiResponse} indicating successful addition of the episode.
     */
    @PostMapping("/seasons/{seasonId}/episodes")
    public ResponseEntity<ApiResponse<Void>> addEpisode(@PathVariable Long seasonId, @Valid @RequestBody EpisodeRequest request) {
        seasonEpisodeService.addEpisode(seasonId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Episode added Successfully", null));
    }
    
    /**
     * Retrieves all episodes for a specific season.
     *
     * @param seasonId The ID of the season for which to retrieve episodes.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                        {@link ApiResponse} with the list of episodes.
     */
    @DeleteMapping("/seasons/{seasonId}")
    public ResponseEntity<ApiResponse<Void>> deleteSeason(@PathVariable Long seasonId) {
        seasonEpisodeService.deleteSeason(seasonId);
        return ResponseEntity.ok(ApiResponse.success("Season deleted Successfully", null));
    }

    /**
     * Deletes an episode by ID.
     *
     * @param episodeId The ID of the episode to delete.
     * @return {@code 200 OK} {@link ResponseEntity} containing an 
     *                        {@link ApiResponse} indicating successful deletion of the episode.
     */
    @DeleteMapping("/episodes/{episodeId}")
    public ResponseEntity<ApiResponse<Void>> deleteEpisode(@PathVariable Long episodeId) {
        seasonEpisodeService.deleteEpisode(episodeId);
        return ResponseEntity.ok(ApiResponse.success("Episode deleted Successfully", null));
    }
}