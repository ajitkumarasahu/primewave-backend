
package com.primewave.ott.video.controller;

import com.primewave.ott.common.response.ApiResponse;
import com.primewave.ott.video.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
public class TranscodingWebhookController {

    private final WebhookService webhookService;

    // AWS EventBridge → SNS → this endpoint when MediaConvert job completes
    @PostMapping("/transcoding-complete")
    public ResponseEntity<ApiResponse<Void>> transcodingComplete(@RequestBody Map<String, String> payload) {
        String jobId = payload.get("jobId");
        String outputFolder = payload.get("outputFolder");
        webhookService.handleTranscodingComplete(jobId, outputFolder);
        return ResponseEntity.ok(ApiResponse.success("Webhook processed", null));
    }
}