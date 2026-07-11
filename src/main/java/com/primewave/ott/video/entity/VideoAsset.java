package com.primewave.ott.video.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "video_assets")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // For MOVIE — links directly to content
    @Column(name = "content_id")
    private Long contentId;

    // For SERIES episode
    @Column(name = "episode_id")
    private Long episodeId;

    @Column(name = "raw_s3_key", length = 500)
    private String rawS3Key;

    @Column(name = "hls_manifest_url", length = 500)
    private String hlsManifestUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private VideoStatus status = VideoStatus.UPLOAD_PENDING;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "mediaconvert_job_id")
    private String mediaconvertJobId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}