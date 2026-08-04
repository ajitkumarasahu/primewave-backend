package com.primewave.ott.playback.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WatchProgressRequest {

    private Long contentId;
    private Long episodeId;

    @NotNull(message = "Progress seconds is required")
    @Min(value = 0, message = "Progress cannot be negative")
    private Integer progressSeconds;

    @NotNull(message = "Completed flag is required")
    private Boolean completed;
}