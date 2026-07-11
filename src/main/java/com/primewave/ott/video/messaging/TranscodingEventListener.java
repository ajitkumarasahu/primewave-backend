package com.primewave.ott.video.messaging;

import com.primewave.ott.video.dto.TranscodingMessage;
import com.primewave.ott.video.service.TranscodingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TranscodingEventListener {

    private final TranscodingService transcodingService;

    @RabbitListener(queues = "${rabbitmq.queue.transcoding}")
    public void onTranscodingEvent(TranscodingMessage message) {
        log.info("Received transcoding event for videoAssetId: {}", message.getVideoAssetId());
        try {
            transcodingService.startTranscoding(message);
        } catch (Exception e) {
            log.error("Transcoding failed for videoAssetId: {}", message.getVideoAssetId(), e);
        }
    }
}