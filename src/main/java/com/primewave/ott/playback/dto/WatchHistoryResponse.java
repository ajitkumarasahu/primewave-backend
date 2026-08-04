package com.primewave.ott.playback.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WatchHistoryResponse {
    private Long id;
    private Long contentId;
    private Long episodeId;
    private Integer progressSeconds;
    private Boolean completed;
    private LocalDateTime lastWatchedAt;
}