package com.primewave.ott.catalog.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SeasonRequest {

    @NotNull(message = "Season number is required")// The number of the season. This field is mandatory and cannot be null.
    private Integer seasonNumber;

    private String title;
}