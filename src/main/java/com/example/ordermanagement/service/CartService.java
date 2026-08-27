package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.AddToCartRequest;
import com.example.ordermanagement.dto.request.UpdateCartItemRequest;
import com.example.ordermanagement.dto.response.CartResponse;

public interface CartService {
    CartResponse getCartByUserId(Long userId);
    CartResponse addItemToCart(Long userId, AddToCartRequest addToCartRequest);
    CartResponse updateCartItem(Long userId, Long itemId, UpdateCartItemRequest updateCartItemRequest);
    CartResponse removeItemFromCart(Long userId, Long itemId);
    void clearCart(Long userId);
}
