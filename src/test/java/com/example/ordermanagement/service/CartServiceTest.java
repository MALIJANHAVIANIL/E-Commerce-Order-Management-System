package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.AddToCartRequest;
import com.example.ordermanagement.dto.response.CartResponse;
import com.example.ordermanagement.entity.Cart;
import com.example.ordermanagement.entity.CartItem;
import com.example.ordermanagement.entity.Product;
import com.example.ordermanagement.entity.User;
import com.example.ordermanagement.exception.InsufficientStockException;
import com.example.ordermanagement.repository.CartItemRepository;
import com.example.ordermanagement.repository.CartRepository;
import com.example.ordermanagement.repository.ProductRepository;
import com.example.ordermanagement.repository.UserRepository;
import com.example.ordermanagement.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private User user;
    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("user@example.com").build();
        cart = Cart.builder().id(10L).user(user).items(new ArrayList<>()).build();
        product = Product.builder()
                .id(100L)
                .name("Keyboard")
                .price(new BigDecimal("49.99"))
                .quantity(10)
                .active(true)
                .build();
    }

    @Test
    void addItemToCart_Success() {
        AddToCartRequest request = AddToCartRequest.builder()
                .productId(100L)
                .quantity(2)
                .build();

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        CartResponse response = cartService.addItemToCart(1L, request);

        assertNotNull(response);
        assertEquals(1, cart.getItems().size());
        assertEquals(2, cart.getItems().get(0).getQuantity());
    }

    @Test
    void addItemToCart_ExceedsStock_ThrowsInsufficientStockException() {
        AddToCartRequest request = AddToCartRequest.builder()
                .productId(100L)
                .quantity(15) // Stock is 10
                .build();

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> cartService.addItemToCart(1L, request));
    }
}
