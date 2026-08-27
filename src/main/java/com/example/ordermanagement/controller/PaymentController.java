package com.example.ordermanagement.controller;

import com.example.ordermanagement.dto.request.PaymentRequest;
import com.example.ordermanagement.dto.response.ApiResponse;
import com.example.ordermanagement.dto.response.PaymentResponse;
import com.example.ordermanagement.entity.Role;
import com.example.ordermanagement.security.UserPrincipal;
import com.example.ordermanagement.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment processing endpoints")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    @Operation(summary = "Process payment", description = "Process payment for an existing pending order")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody PaymentRequest paymentRequest) {
        PaymentResponse response = paymentService.processPayment(userPrincipal.getId(), paymentRequest);
        return ResponseEntity.ok(ApiResponse.success("Payment processed successfully", response));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment by order ID", description = "Retrieve payment transaction details for an order")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long orderId) {
        boolean isAdmin = userPrincipal.getUser().getRole() == Role.ADMIN;
        PaymentResponse response = paymentService.getPaymentByOrderId(orderId, userPrincipal.getId(), isAdmin);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
