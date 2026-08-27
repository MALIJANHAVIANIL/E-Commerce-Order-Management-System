package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.ProductRequest;
import com.example.ordermanagement.dto.response.ProductResponse;
import com.example.ordermanagement.entity.Category;
import com.example.ordermanagement.entity.Product;
import com.example.ordermanagement.exception.BadRequestException;
import com.example.ordermanagement.exception.InsufficientStockException;
import com.example.ordermanagement.exception.ResourceNotFoundException;
import com.example.ordermanagement.repository.CategoryRepository;
import com.example.ordermanagement.repository.ProductRepository;
import com.example.ordermanagement.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Category category;
    private Product product;
    private ProductRequest productRequest;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Electronics")
                .active(true)
                .build();

        product = Product.builder()
                .id(100L)
                .name("Wireless Mouse")
                .sku("SKU-MOUSE-01")
                .price(new BigDecimal("29.99"))
                .quantity(50)
                .category(category)
                .active(true)
                .build();

        productRequest = ProductRequest.builder()
                .name("Wireless Mouse")
                .sku("SKU-MOUSE-01")
                .price(new BigDecimal("29.99"))
                .quantity(50)
                .categoryId(1L)
                .active(true)
                .build();
    }

    @Test
    void createProduct_Success() {
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponse response = productService.createProduct(productRequest);

        assertNotNull(response);
        assertEquals("Wireless Mouse", response.getName());
        assertEquals("SKU-MOUSE-01", response.getSku());
    }

    @Test
    void createProduct_DuplicateSku_ThrowsBadRequestException() {
        when(productRepository.existsBySku("SKU-MOUSE-01")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> productService.createProduct(productRequest));
    }

    @Test
    void updateStock_DeductStock_Success() {
        when(productRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        productService.updateStock(100L, -10);

        assertEquals(40, product.getQuantity());
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void updateStock_InsufficientStock_ThrowsInsufficientStockException() {
        when(productRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> productService.updateStock(100L, -60));
    }

    @Test
    void getProductById_NotFound_ThrowsResourceNotFoundException() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999L));
    }
}
