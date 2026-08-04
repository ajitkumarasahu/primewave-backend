package com.primewave.ott.catalog.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SeasonRequest {


    /**
     * The number of the season.
     * <p>
     * This value represents the sequence of the season
     * (e.g., Season 1, Season 2, Season 3).
     * This field is mandatory and cannot be null.
     */
    @NotNull(message = "Season number is required")// The number of the season. This field is mandatory and cannot be null.
    private Integer seasonNumber;

    /**
     * The title of the season.
     * <p>
     * Represents the name displayed to users.
     * Example:
     * "The Beginning"
     */
    private String title;
}