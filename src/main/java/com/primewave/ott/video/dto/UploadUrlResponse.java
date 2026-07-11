package com.primewave.ott.video.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadUrlResponse {
    private Long videoAssetId;
    private String uploadUrl;     // pre-signed S3 PUT URL
    private String s3Key;         // key to reference after upload
    private int expiresInMinutes;
}