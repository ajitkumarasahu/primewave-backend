package com.primewave.ott.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queue.transcoding}")
    private String transcodingQueue;

    @Value("${rabbitmq.exchange.transcoding}")
    private String transcodingExchange;

    @Value("${rabbitmq.routing-key.transcoding}")
    private String transcodingRoutingKey;

    @Bean
    public Queue transcodingQueue() {
        return QueueBuilder.durable(transcodingQueue).build();
    }

    @Bean
    public DirectExchange transcodingExchange() {
        return new DirectExchange(transcodingExchange);
    }

    @Bean
    public Binding transcodingBinding() {
        return BindingBuilder
                .bind(transcodingQueue())
                .to(transcodingExchange())
                .with(transcodingRoutingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}