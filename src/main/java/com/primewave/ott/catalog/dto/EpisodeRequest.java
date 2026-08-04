package com.primewave.ott.catalog.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EpisodeRequest {
    
    /**
     * The sequential number of the episode within a season.
     * <p>
     * This field is mandatory and cannot be null.
     * Example:
     * Episode 1, Episode 2, Episode 3
     */
    @NotNull(message = "Episode number is required")
    private Integer episodeNumber;

    /**
     * The title of the episode.
     * <p>
     * Represents the name displayed to users.
     * Example:
     * "The Beginning"
     */
    private String title;

    /**
     * The description or synopsis of the episode.
     * <p>
     * Provides a brief overview of the episode's storyline.
     */
    private String description;

    /**
     * The duration of the episode in seconds.
     * <p>
     * Represents the total playback time.
     * Example:
     * 1800 = 30 minutes
     * 3600 = 60 minutes
     */
    private Integer durationSeconds;

    /**
     * URL of the episode's thumbnail image.
     * <p>
     * Stores the location of the image displayed as the
     * episode's preview or cover.
     * Example:
     * https://example.com/thumbnails/episode1.jpg
     */
    private String thumbnailUrl;
}