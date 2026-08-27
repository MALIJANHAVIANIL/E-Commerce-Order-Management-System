package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.PaymentRequest;
import com.example.ordermanagement.dto.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse processPayment(Long userId, PaymentRequest paymentRequest);
    PaymentResponse getPaymentByOrderId(Long orderId, Long userId, boolean isAdmin);
}
