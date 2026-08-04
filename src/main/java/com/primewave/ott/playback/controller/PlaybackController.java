package com.primewave.ott.playback.controller;

import com.primewave.ott.common.response.ApiResponse;
import com.primewave.ott.playback.dto.*;
import com.primewave.ott.playback.service.PlaybackService;
import com.primewave.ott.playback.service.WatchHistoryService;
import com.primewave.ott.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/playback")
@RequiredArgsConstructor
public class PlaybackController {

    private final PlaybackService playbackService;
    private final WatchHistoryService watchHistoryService;

    // Get signed playback URL — core endpoint
    @PostMapping("/stream")
    public ResponseEntity<ApiResponse<PlaybackResponse>> getStreamUrl(
            @AuthenticationPrincipal User user,
            @RequestBody PlaybackRequest request) {
        return ResponseEntity.ok(
            ApiResponse.success("Playback URL generated successfully",
            playbackService.getPlaybackUrl(user, request))
        );
    }

    // Player calls this every ~30s to update watch position
    @PostMapping("/progress")
    public ResponseEntity<ApiResponse<Void>> updateProgress(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody WatchProgressRequest request) {
        watchHistoryService.updateProgress(user, request);
        return ResponseEntity.ok(ApiResponse.success("Progress saved successfully", null));
    }

    // "Continue watching" row — incomplete content ordered by last watched
    @GetMapping("/continue-watching")
    public ResponseEntity<ApiResponse<List<WatchHistoryResponse>>> getContinueWatching(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(
                ApiResponse.success("Continue watching fetched successfully",
                        watchHistoryService.getContinueWatching(user.getId()))
        );
    }

    // Full paginated watch history
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<Page<WatchHistoryResponse>>> getHistory(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
                ApiResponse.success("Watch history fetched successfully",
                        watchHistoryService.getFullHistory(user.getId(), PageRequest.of(page, size)))
        );
    }
}