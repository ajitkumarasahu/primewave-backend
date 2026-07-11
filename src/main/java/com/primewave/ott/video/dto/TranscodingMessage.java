package com.primewave.ott.video.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranscodingMessage implements Serializable {
    private Long videoAssetId;
    private String rawS3Key;
    private Long contentId;
    private Long episodeId;
}