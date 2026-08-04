package com.primewave.ott.playback.repository;

import com.primewave.ott.playback.entity.WatchHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WatchHistoryRepository extends JpaRepository<WatchHistory, Long> {

    Optional<WatchHistory> findByUserIdAndContentId(Long userId, Long contentId);

    Optional<WatchHistory> findByUserIdAndEpisodeId(Long userId, Long episodeId);

    // Continue watching — ordered by most recently watched
    List<WatchHistory> findByUserIdAndCompletedFalseOrderByLastWatchedAtDesc(Long userId);

    // Full watch history paginated
    Page<WatchHistory> findByUserIdOrderByLastWatchedAtDesc(Long userId, Pageable pageable);
}