package com.primewave.ott.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UploadUrlRequest {

    // Either contentId (movie) or episodeId (series episode) must be provided
    private Long contentId;
    private Long episodeId;

    @NotBlank(message = "File name is required")
    private String fileName;

    @NotBlank(message = "Content type is required")
    private String contentType; // e.g. video/mp4
}