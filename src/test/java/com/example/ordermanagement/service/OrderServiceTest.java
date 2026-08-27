package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.OrderRequest;
import com.example.ordermanagement.dto.response.OrderResponse;
import com.example.ordermanagement.entity.*;
import com.example.ordermanagement.exception.BadRequestException;
import com.example.ordermanagement.repository.CartRepository;
import com.example.ordermanagement.repository.OrderRepository;
import com.example.ordermanagement.repository.UserRepository;
import com.example.ordermanagement.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductService productService;

    @Mock
    private CouponService couponService;

    @Mock
    private KafkaProducerService kafkaProducerService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User user;
    private Product product;
    private Cart cart;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("john@example.com").build();
        product = Product.builder().id(10L).name("Laptop").price(new BigDecimal("1000.00")).quantity(5).build();

        cart = Cart.builder().id(100L).user(user).items(new ArrayList<>()).build();
        cartItem = CartItem.builder().id(50L).cart(cart).product(product).quantity(1).price(new BigDecimal("1000.00")).build();
        cart.getItems().add(cartItem);
    }

    @Test
    void createOrder_Success() {
        OrderRequest request = OrderRequest.builder()
                .shippingAddress("123 Main St, NY")
                .couponCode("SAVE10")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(couponService.calculateDiscount("SAVE10", new BigDecimal("1000.00")))
                .thenReturn(new BigDecimal("100.00"));

        Order savedOrder = Order.builder()
                .id(500L)
                .orderNumber("ORD-12345678")
                .user(user)
                .totalAmount(new BigDecimal("1000.00"))
                .discountAmount(new BigDecimal("100.00"))
                .finalAmount(new BigDecimal("900.00"))
                .orderStatus(OrderStatus.PLACED)
                .paymentStatus(PaymentStatus.PENDING)
                .shippingAddress("123 Main St, NY")
                .couponCode("SAVE10")
                .items(List.of(OrderItem.builder().id(1L).product(product).quantity(1).price(new BigDecimal("1000.00")).build()))
                .build();

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.createOrder(1L, request);

        assertNotNull(response);
        assertEquals("ORD-12345678", response.getOrderNumber());
        assertEquals(new BigDecimal("900.00"), response.getFinalAmount());
        verify(productService, times(1)).updateStock(10L, -1);
        verify(kafkaProducerService, times(1)).sendOrderCreatedEvent(any());
    }

    @Test
    void createOrder_EmptyCart_ThrowsBadRequestException() {
        cart.getItems().clear();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        OrderRequest request = OrderRequest.builder().shippingAddress("123 Main St").build();

        assertThrows(BadRequestException.class, () -> orderService.createOrder(1L, request));
    }
}
