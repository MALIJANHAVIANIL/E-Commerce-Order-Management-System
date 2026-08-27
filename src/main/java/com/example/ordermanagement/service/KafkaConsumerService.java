package com.example.ordermanagement.service;

import com.example.ordermanagement.config.KafkaConfig;
import com.example.ordermanagement.event.OrderCreatedEvent;
import com.example.ordermanagement.event.OrderStatusChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import org.springframework.context.annotation.Profile;

@Service
@Profile("!test")
@Slf4j
public class KafkaConsumerService {

    @KafkaListener(topics = KafkaConfig.ORDER_CREATED_TOPIC, groupId = "order-management-group")
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent: Order #{} created for User #{} with amount {}",
                event.getOrderNumber(), event.getUserId(), event.getFinalAmount());
    }

    @KafkaListener(topics = KafkaConfig.ORDER_STATUS_TOPIC, groupId = "order-management-group")
    public void handleOrderStatusChangedEvent(OrderStatusChangedEvent event) {
        log.info("Received OrderStatusChangedEvent: Order #{} status changed from {} to {}",
                event.getOrderNumber(), event.getOldStatus(), event.getNewStatus());
    }
}
