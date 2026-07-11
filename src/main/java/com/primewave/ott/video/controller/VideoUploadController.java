package com.primewave.ott.video.controller;

import com.primewave.ott.common.response.ApiResponse;
import com.primewave.ott.video.dto.UploadUrlRequest;
import com.primewave.ott.video.dto.UploadUrlResponse;
import com.primewave.ott.video.dto.VideoAssetResponse;
import com.primewave.ott.video.service.VideoUploadService;
import com.primewave.ott.video.service.WebhookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/video")
@RequiredArgsConstructor
public class VideoUploadController {

    private final VideoUploadService videoUploadService;
    private final WebhookService webhookService;

    // Step 1: Get pre-signed URL to upload video directly to S3
    @PostMapping("/upload-url")
    public ResponseEntity<ApiResponse<UploadUrlResponse>> generateUploadUrl(@Valid @RequestBody UploadUrlRequest request) {

        return ResponseEntity.ok(
            ApiResponse.success("Upload URL generated Successfully", videoUploadService.generateUploadUrl(request))
        );
    }

    // Step 2: Confirm upload done → triggers transcoding
    @PostMapping("/{videoAssetId}/confirm-upload")
    public ResponseEntity<ApiResponse<VideoAssetResponse>> confirmUpload(@PathVariable Long videoAssetId) {
            
        return ResponseEntity.ok(
            ApiResponse.success("Transcoding triggered Successfully", videoUploadService.confirmUpload(videoAssetId))
        );
    }

    // Poll status (UPLOAD_PENDING → UPLOADED → TRANSCODING → READY/FAILED)
    @GetMapping("/{videoAssetId}/status")
    public ResponseEntity<ApiResponse<VideoAssetResponse>> getStatus(@PathVariable Long videoAssetId) {
            
        return ResponseEntity.ok(
            
            ApiResponse.success("Status fetched Successfully", videoUploadService.getStatus(videoAssetId))
        );
    }

    // Dev-only: manually mark video as READY with a custom HLS URL
    @PostMapping("/{videoAssetId}/mark-ready")
    public ResponseEntity<ApiResponse<Void>> markReady(@PathVariable Long videoAssetId, @RequestParam String hlsManifestUrl) {
    
        webhookService.markReadyManually(videoAssetId, hlsManifestUrl);
        return ResponseEntity.ok(
            ApiResponse.success("Marked as READY Successfully", null)
        );
    }
}