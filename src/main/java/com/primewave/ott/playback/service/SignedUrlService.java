package com.primewave.ott.playback.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cloudfront.CloudFrontUtilities;
import software.amazon.awssdk.services.cloudfront.model.CannedSignerRequest;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Slf4j
public class SignedUrlService {

    @Value("${aws.cloudfront.domain}")
    private String cloudfrontDomain;

    @Value("${aws.cloudfront.key-pair-id}")
    private String keyPairId;

    @Value("${aws.cloudfront.signed-url-expiration-minutes}")
    private int expirationMinutes;

    @Value("${aws.cloudfront.private-key-path}")
    private Resource privateKeyResource;

    private final CloudFrontUtilities cloudFrontUtilities = CloudFrontUtilities.create();

    /**
     * Generates a short-lived signed CloudFront URL for an HLS manifest.
     * The HLS player will use this URL to fetch the manifest and then
     * request the individual .ts segments.
     *
     * Note: For full segment-level protection you would use CloudFront
     * signed cookies instead (covers the manifest + all segment requests
     * without needing to sign each individually). Signed URLs are simpler
     * for getting started and work well for single-file access.
     */
    public String generateSignedUrl(String hlsManifestPath) {
        try {
            String resourceUrl = cloudfrontDomain + "/" + hlsManifestPath;
            Instant expiration = Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES);

            Path privateKeyPath = privateKeyResource.getFile().toPath();

            CannedSignerRequest signerRequest = CannedSignerRequest.builder()
                    .resourceUrl(resourceUrl)
                    .privateKey(privateKeyPath)
                    .keyPairId(keyPairId)
                    .expirationDate(expiration)
                    .build();

            return cloudFrontUtilities.getSignedUrlWithCannedPolicy(signerRequest)
                    .url()
                    .toString();

        } catch (Exception e) {
            log.error("Failed to generate signed CloudFront URL for path: {}", hlsManifestPath, e);
            throw new RuntimeException("Could not generate playback URL. Please try again.");
        }
    }

    public int getExpirationMinutes() {
        return expirationMinutes;
    }

    /**
     * Dev mode: returns the raw HLS URL without CloudFront signing.
     * Useful when you don't have CloudFront set up locally.
     */
    public String generateUnsignedUrl(String hlsManifestUrl) {
        log.warn("DEV MODE: Returning unsigned HLS URL — do not use in production");
        return hlsManifestUrl;
    }
}