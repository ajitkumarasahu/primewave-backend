package com.primewave.ott.video.service;

import com.primewave.ott.video.entity.VideoAsset;
import com.primewave.ott.video.entity.VideoStatus;
import com.primewave.ott.video.repository.VideoAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final VideoAssetRepository videoAssetRepository;

    @Value("${aws.cloudfront.domain}")
    private String cloudfrontDomain;

    // Called when MediaConvert fires EventBridge → your webhook
    public void handleTranscodingComplete(String jobId, String outputFolder) {
        VideoAsset asset = videoAssetRepository.findByMediaconvertJobId(jobId).orElseThrow(() -> new RuntimeException("VideoAsset not found for jobId: " + jobId));
              
        // HLS manifest URL served via CloudFront CDN
        String hlsUrl = cloudfrontDomain + "/" + outputFolder + "index.m3u8";

        asset.setStatus(VideoStatus.READY);
        asset.setHlsManifestUrl(hlsUrl);
        videoAssetRepository.save(asset);

        log.info("Transcoding complete. HLS URL set for videoAssetId: {}", asset.getId());
    }

    // Dev-only: manually mark as READY without going through AWS
    public VideoAsset markReadyManually(Long videoAssetId, String hlsManifestUrl) {
        VideoAsset asset = videoAssetRepository.findById(videoAssetId).orElseThrow(() -> new RuntimeException("VideoAsset not found: " + videoAssetId));

        asset.setStatus(VideoStatus.READY);
        asset.setHlsManifestUrl(hlsManifestUrl);
        return videoAssetRepository.save(asset);
    }
}