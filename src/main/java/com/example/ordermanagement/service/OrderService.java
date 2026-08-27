package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.OrderRequest;
import com.example.ordermanagement.dto.request.OrderStatusUpdateRequest;
import com.example.ordermanagement.dto.response.OrderResponse;
import com.example.ordermanagement.dto.response.PagedResponse;
import com.example.ordermanagement.entity.OrderStatus;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponse createOrder(Long userId, OrderRequest orderRequest);
    OrderResponse getOrderById(Long id, Long userId, boolean isAdmin);
    OrderResponse getOrderByOrderNumber(String orderNumber, Long userId, boolean isAdmin);
    PagedResponse<OrderResponse> getUserOrders(Long userId, OrderStatus status, Pageable pageable);
    PagedResponse<OrderResponse> getAllOrders(OrderStatus status, Pageable pageable);
    OrderResponse updateOrderStatus(Long orderId, OrderStatusUpdateRequest request);
    OrderResponse cancelOrder(Long orderId, Long userId, boolean isAdmin);
}
