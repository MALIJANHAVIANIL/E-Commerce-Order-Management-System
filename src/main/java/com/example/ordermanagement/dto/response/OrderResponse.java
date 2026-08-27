package com.example.ordermanagement.dto.response;

import com.example.ordermanagement.entity.OrderStatus;
import com.example.ordermanagement.entity.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private Long id;

    private String orderNumber;

    private Long userId;

    private String userEmail;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal finalAmount;

    private OrderStatus orderStatus;

    private PaymentStatus paymentStatus;

    private String shippingAddress;

    private String couponCode;

    @Builder.Default
    private List<OrderItemResponse> items = new ArrayList<>();

    private LocalDateTime createdAt;
}
