package com.primewave.ott.playback.service;

import com.primewave.ott.common.exception.BadRequestException;
import com.primewave.ott.playback.dto.WatchHistoryResponse;
import com.primewave.ott.playback.dto.WatchProgressRequest;
import com.primewave.ott.playback.entity.WatchHistory;
import com.primewave.ott.playback.repository.WatchHistoryRepository;
import com.primewave.ott.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WatchHistoryService {

    private final WatchHistoryRepository watchHistoryRepository;

    @Transactional
    public void updateProgress(User user, WatchProgressRequest request) {
        if (request.getContentId() == null && request.getEpisodeId() == null) {
            throw new BadRequestException("Either contentId or episodeId must be provided");
        }

        WatchHistory history;

        if (request.getContentId() != null) {
            history = watchHistoryRepository
                    .findByUserIdAndContentId(user.getId(), request.getContentId())
                    .orElse(WatchHistory.builder()
                            .user(user)
                            .contentId(request.getContentId())
                            .build());
        } else {
            history = watchHistoryRepository
                    .findByUserIdAndEpisodeId(user.getId(), request.getEpisodeId())
                    .orElse(WatchHistory.builder()
                            .user(user)
                            .episodeId(request.getEpisodeId())
                            .build());
        }

        history.setProgressSeconds(request.getProgressSeconds());
        history.setCompleted(request.getCompleted());
        watchHistoryRepository.save(history);

        log.info("Watch progress updated for userId: {}, progress: {}s",
                user.getId(), request.getProgressSeconds());
    }

    public List<WatchHistoryResponse> getContinueWatching(Long userId) {
        return watchHistoryRepository
                .findByUserIdAndCompletedFalseOrderByLastWatchedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public Page<WatchHistoryResponse> getFullHistory(Long userId, Pageable pageable) {
        return watchHistoryRepository
                .findByUserIdOrderByLastWatchedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    public Integer getResumePosition(Long userId, Long contentId, Long episodeId) {
        Optional<WatchHistory> history = contentId != null
                ? watchHistoryRepository.findByUserIdAndContentId(userId, contentId)
                : watchHistoryRepository.findByUserIdAndEpisodeId(userId, episodeId);

        return history
                .filter(h -> !h.getCompleted())
                .map(WatchHistory::getProgressSeconds)
                .orElse(0);
    }

    private WatchHistoryResponse toResponse(WatchHistory h) {
        return WatchHistoryResponse.builder()
                .id(h.getId())
                .contentId(h.getContentId())
                .episodeId(h.getEpisodeId())
                .progressSeconds(h.getProgressSeconds())
                .completed(h.getCompleted())
                .lastWatchedAt(h.getLastWatchedAt())
                .build();
    }
}