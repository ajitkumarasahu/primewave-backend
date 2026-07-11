package com.primewave.ott.video.service;

import com.primewave.ott.common.exception.BadRequestException;
import com.primewave.ott.video.dto.*;
import com.primewave.ott.video.entity.VideoAsset;
import com.primewave.ott.video.entity.VideoStatus;
import com.primewave.ott.video.messaging.TranscodingEventPublisher;
import com.primewave.ott.video.repository.VideoAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoUploadService {

    private final VideoAssetRepository videoAssetRepository;
    private final S3Presigner s3Presigner;
    private final TranscodingEventPublisher transcodingEventPublisher;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.presigned-url-expiration-minutes}")
    private int presignedUrlExpirationMinutes;

    // Step 1: Admin requests a pre-signed upload URL
    public UploadUrlResponse generateUploadUrl(UploadUrlRequest request) {
        if (request.getContentId() == null && request.getEpisodeId() == null) {
            throw new BadRequestException("Either contentId or episodeId must be provided");
        }

        String folder = request.getContentId() != null
            ? "raw/content/" + request.getContentId()
            : "raw/episode/" + request.getEpisodeId();

        String s3Key = folder + "/" + UUID.randomUUID() + "_" + request.getFileName();

        // Create VideoAsset record in UPLOAD_PENDING state
        VideoAsset asset = VideoAsset.builder()
            .contentId(request.getContentId())
            .episodeId(request.getEpisodeId())
            .rawS3Key(s3Key)
            .status(VideoStatus.UPLOAD_PENDING)
            .build();

        VideoAsset saved = videoAssetRepository.save(asset);

        // Generate pre-signed S3 PUT URL
        PutObjectRequest putRequest = PutObjectRequest.builder()
            .bucket(bucketName)
            .key(s3Key)
            .contentType(request.getContentType())
            .build();

            PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(r ->
                r.putObjectRequest(putRequest)
                .signatureDuration(Duration.ofMinutes(presignedUrlExpirationMinutes))
        );

        log.info("Generated pre-signed upload URL for videoAssetId: {}", saved.getId());

        return UploadUrlResponse.builder()
            .videoAssetId(saved.getId())
            .uploadUrl(presignedRequest.url().toString())
            .s3Key(s3Key)
            .expiresInMinutes(presignedUrlExpirationMinutes)
            .build();
    }

    // Step 2: Admin calls this after uploading the file directly to S3
    public VideoAssetResponse confirmUpload(Long videoAssetId) {
        VideoAsset asset = videoAssetRepository.findById(videoAssetId).orElseThrow(() -> new BadRequestException("VideoAsset not found: " + videoAssetId));
                
        asset.setStatus(VideoStatus.UPLOADED);
        videoAssetRepository.save(asset);

        // Publish async transcoding event
        TranscodingMessage message = TranscodingMessage.builder()
            .videoAssetId(asset.getId())
            .rawS3Key(asset.getRawS3Key())
            .contentId(asset.getContentId())
            .episodeId(asset.getEpisodeId())
            .build();

        transcodingEventPublisher.publish(message);

        log.info("Upload confirmed and transcoding triggered for videoAssetId: {}", asset.getId());

        return toResponse(asset);
    }

    // Check current status of a video asset
    public VideoAssetResponse getStatus(Long videoAssetId) {
        VideoAsset asset = videoAssetRepository.findById(videoAssetId).orElseThrow(() -> new BadRequestException("VideoAsset not found: " + videoAssetId));    
        return toResponse(asset);
    }

    private VideoAssetResponse toResponse(VideoAsset asset) {
        return VideoAssetResponse.builder()
            .id(asset.getId())
            .contentId(asset.getContentId())
            .episodeId(asset.getEpisodeId())
            .rawS3Key(asset.getRawS3Key())
            .hlsManifestUrl(asset.getHlsManifestUrl())
            .status(asset.getStatus())
            .durationSeconds(asset.getDurationSeconds())
            .build();
    }
}