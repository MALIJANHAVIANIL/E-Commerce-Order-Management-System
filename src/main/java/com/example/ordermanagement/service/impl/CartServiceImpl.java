package com.example.ordermanagement.service.impl;

import com.example.ordermanagement.dto.request.AddToCartRequest;
import com.example.ordermanagement.dto.request.UpdateCartItemRequest;
import com.example.ordermanagement.dto.response.CartItemResponse;
import com.example.ordermanagement.dto.response.CartResponse;
import com.example.ordermanagement.entity.Cart;
import com.example.ordermanagement.entity.CartItem;
import com.example.ordermanagement.entity.Product;
import com.example.ordermanagement.entity.User;
import com.example.ordermanagement.exception.BadRequestException;
import com.example.ordermanagement.exception.InsufficientStockException;
import com.example.ordermanagement.exception.ResourceNotFoundException;
import com.example.ordermanagement.repository.CartItemRepository;
import com.example.ordermanagement.repository.CartRepository;
import com.example.ordermanagement.repository.ProductRepository;
import com.example.ordermanagement.repository.UserRepository;
import com.example.ordermanagement.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCartByUserId(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItemToCart(Long userId, AddToCartRequest addToCartRequest) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(addToCartRequest.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", addToCartRequest.getProductId()));

        if (!product.isActive()) {
            throw new BadRequestException("Product '" + product.getName() + "' is not active");
        }

        if (product.getQuantity() < addToCartRequest.getQuantity()) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }

        Optional<CartItem> existingItemOpt = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            int newQuantity = existingItem.getQuantity() + addToCartRequest.getQuantity();
            if (product.getQuantity() < newQuantity) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
            }
            existingItem.setQuantity(newQuantity);
            existingItem.setPrice(product.getPrice());
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(addToCartRequest.getQuantity())
                    .price(product.getPrice())
                    .build();
            cart.getItems().add(newItem);
        }

        Cart updatedCart = cartRepository.save(cart);
        return mapToResponse(updatedCart);
    }

    @Override
    @Transactional
    public CartResponse updateCartItem(Long userId, Long itemId, UpdateCartItemRequest updateCartItemRequest) {
        Cart cart = getOrCreateCart(userId);

        CartItem itemToUpdate = cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        Product product = itemToUpdate.getProduct();
        if (product.getQuantity() < updateCartItemRequest.getQuantity()) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }

        itemToUpdate.setQuantity(updateCartItemRequest.getQuantity());
        itemToUpdate.setPrice(product.getPrice());

        Cart updatedCart = cartRepository.save(cart);
        return mapToResponse(updatedCart);
    }

    @Override
    @Transactional
    public CartResponse removeItemFromCart(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);

        boolean removed = cart.getItems().removeIf(item -> item.getId().equals(itemId));
        if (!removed) {
            throw new ResourceNotFoundException("CartItem", "id", itemId);
        }

        Cart updatedCart = cartRepository.save(cart);
        return mapToResponse(updatedCart);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
                    Cart newCart = Cart.builder()
                            .user(user)
                            .items(new ArrayList<>())
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    private CartResponse mapToResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems() != null ? cart.getItems().stream()
                .map(item -> {
                    BigDecimal subTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return CartItemResponse.builder()
                            .id(item.getId())
                            .productId(item.getProduct().getId())
                            .productName(item.getProduct().getName())
                            .productSku(item.getProduct().getSku())
                            .productImageUrl(item.getProduct().getImageUrl())
                            .price(item.getPrice())
                            .quantity(item.getQuantity())
                            .subTotal(subTotal)
                            .build();
                })
                .collect(Collectors.toList()) : new ArrayList<>();

        BigDecimal totalPrice = itemResponses.stream()
                .map(CartItemResponse::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalItems = itemResponses.stream()
                .mapToInt(CartItemResponse::getQuantity)
                .sum();

        return CartResponse.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .items(itemResponses)
                .totalPrice(totalPrice)
                .totalItems(totalItems)
                .build();
    }
}
