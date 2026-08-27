package com.example.ordermanagement.service;

import com.example.ordermanagement.config.KafkaConfig;
import com.example.ordermanagement.event.OrderCreatedEvent;
import com.example.ordermanagement.event.OrderStatusChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    public KafkaProducerService(@Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Publishing OrderCreatedEvent for order: {}", event.getOrderNumber());
        if (kafkaTemplate != null) {
            try {
                kafkaTemplate.send(KafkaConfig.ORDER_CREATED_TOPIC, event.getOrderNumber(), event);
            } catch (Exception ex) {
                log.error("Failed to publish OrderCreatedEvent for order: {}", event.getOrderNumber(), ex);
            }
        }
    }

    public void sendOrderStatusChangedEvent(OrderStatusChangedEvent event) {
        log.info("Publishing OrderStatusChangedEvent for order: {} status: {}", event.getOrderNumber(), event.getNewStatus());
        if (kafkaTemplate != null) {
            try {
                kafkaTemplate.send(KafkaConfig.ORDER_STATUS_TOPIC, event.getOrderNumber(), event);
            } catch (Exception ex) {
                log.error("Failed to publish OrderStatusChangedEvent for order: {}", event.getOrderNumber(), ex);
            }
        }
    }
}
