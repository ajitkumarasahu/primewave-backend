package com.primewave.ott.video.repository;

import com.primewave.ott.video.entity.VideoAsset;
import com.primewave.ott.video.entity.VideoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VideoAssetRepository extends JpaRepository<VideoAsset, Long> {
    Optional<VideoAsset> findByContentId(Long contentId);
    Optional<VideoAsset> findByEpisodeId(Long episodeId);
    Optional<VideoAsset> findByMediaconvertJobId(String jobId);
    Optional<VideoAsset> findByStatus(VideoStatus status);
}