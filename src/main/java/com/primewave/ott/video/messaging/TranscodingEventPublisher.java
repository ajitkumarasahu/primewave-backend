package com.primewave.ott.video.messaging;

import com.primewave.ott.video.dto.TranscodingMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TranscodingEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.transcoding}")
    private String exchange;

    @Value("${rabbitmq.routing-key.transcoding}")
    private String routingKey;

    public void publish(TranscodingMessage message) {
        log.info("Publishing transcoding event for videoAssetId: {}", message.getVideoAssetId());
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
    }
}