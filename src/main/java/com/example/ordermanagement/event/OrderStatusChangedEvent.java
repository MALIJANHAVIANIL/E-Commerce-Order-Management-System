package com.example.ordermanagement.event;

import com.example.ordermanagement.entity.OrderStatus;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusChangedEvent implements Serializable {

    private Long orderId;

    private String orderNumber;

    private OrderStatus oldStatus;

    private OrderStatus newStatus;

    private LocalDateTime timestamp;
}
