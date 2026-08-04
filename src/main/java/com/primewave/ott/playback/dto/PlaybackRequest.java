package com.primewave.ott.playback.dto;

import lombok.Data;

@Data
public class PlaybackRequest {
    // Pass either contentId (movie) or episodeId (series episode)
    private Long contentId;
    private Long episodeId;
}