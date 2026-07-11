package com.primewave.ott.video.dto;

import com.primewave.ott.video.entity.VideoStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoAssetResponse {
    private Long id;
    private Long contentId;
    private Long episodeId;
    private String rawS3Key;
    private String hlsManifestUrl;
    private VideoStatus status;
    private Integer durationSeconds;
}