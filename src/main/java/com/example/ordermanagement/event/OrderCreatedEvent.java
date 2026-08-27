package com.example.ordermanagement.event;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCreatedEvent implements Serializable {

    private Long orderId;

    private String orderNumber;

    private Long userId;

    private BigDecimal finalAmount;

    private LocalDateTime timestamp;
}
