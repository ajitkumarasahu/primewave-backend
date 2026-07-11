package com.primewave.ott.catalog.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EpisodeRequest {
    @NotNull(message = "Episode number is required")
    private Integer episodeNumber;
    private String title;
    private String description;
    private Integer durationSeconds;
    private String thumbnailUrl;
}