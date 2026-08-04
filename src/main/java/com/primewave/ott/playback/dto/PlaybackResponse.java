package com.primewave.ott.playback.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaybackResponse {
    private String signedHlsUrl;          // Short-lived signed CloudFront URL
    private String tokenType;             // "CLOUDFRONT_SIGNED"
    private int expiresInMinutes;
    private Integer resumeFromSeconds;    // Where to resume from (watch history)
    private Long contentId;
    private Long episodeId;
}