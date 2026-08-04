package com.primewave.ott.playback.service;

import com.primewave.ott.common.exception.BadRequestException;
import com.primewave.ott.common.exception.ResourceNotFoundException;
import com.primewave.ott.playback.dto.PlaybackRequest;
import com.primewave.ott.playback.dto.PlaybackResponse;
import com.primewave.ott.user.entity.User;
import com.primewave.ott.video.entity.VideoAsset;
import com.primewave.ott.video.entity.VideoStatus;
import com.primewave.ott.video.repository.VideoAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaybackService {

    private final EntitlementService entitlementService;
    private final SignedUrlService signedUrlService;
    private final WatchHistoryService watchHistoryService;
    private final VideoAssetRepository videoAssetRepository;

    public PlaybackResponse getPlaybackUrl(User user, PlaybackRequest request) {
        if (request.getContentId() == null && request.getEpisodeId() == null) {
            throw new BadRequestException("Either contentId or episodeId must be provided");
        }

        // 1. Check entitlement — must have active subscription
        entitlementService.checkEntitlement(user.getId());

        // 2. Fetch video asset
        VideoAsset asset = resolveVideoAsset(request);

        // 3. Check asset is ready for playback
        if (asset.getStatus() != VideoStatus.READY) {
            throw new BadRequestException(
                "This content is not yet available for playback. Status: " + asset.getStatus()
            );
        }

        if (asset.getHlsManifestUrl() == null || asset.getHlsManifestUrl().isBlank()) {
            throw new BadRequestException("HLS manifest not available for this content");
        }

        // 4. Generate signed CloudFront URL
        // Extract the path portion from the full HLS URL
        // e.g. "https://cdn.primewave.com/hls/content/1/index.m3u8"
        //   → "hls/content/1/index.m3u8"
        String hlsPath = extractPathFromUrl(asset.getHlsManifestUrl());
        String signedUrl = signedUrlService.generateSignedUrl(hlsPath);

        // 5. Fetch resume position from watch history
        Integer resumeFrom = watchHistoryService.getResumePosition(
                user.getId(),
                request.getContentId(),
                request.getEpisodeId()
        );

        log.info("Playback URL generated for userId: {}, contentId: {}, episodeId: {}",
                user.getId(), request.getContentId(), request.getEpisodeId());

        return PlaybackResponse.builder()
                .signedHlsUrl(signedUrl)
                .tokenType("CLOUDFRONT_SIGNED")
                .expiresInMinutes(signedUrlService.getExpirationMinutes())
                .resumeFromSeconds(resumeFrom)
                .contentId(request.getContentId())
                .episodeId(request.getEpisodeId())
                .build();
    }

    private VideoAsset resolveVideoAsset(PlaybackRequest request) {
        if (request.getContentId() != null) {
            return videoAssetRepository.findByContentId(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No video found for contentId: " + request.getContentId()));
        } else {
            return videoAssetRepository.findByEpisodeId(request.getEpisodeId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No video found for episodeId: " + request.getEpisodeId()));
        }
    }

    private String extractPathFromUrl(String fullUrl) {
        // Strips the CloudFront domain prefix to get the S3/CDN path
        try {
            java.net.URL url = new java.net.URL(fullUrl);
            String path = url.getPath();
            // Remove leading slash
            return path.startsWith("/") ? path.substring(1) : path;
        } catch (Exception e) {
            // Fallback: return the URL as-is if parsing fails
            return fullUrl;
        }
    }
}