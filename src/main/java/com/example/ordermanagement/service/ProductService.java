package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.ProductRequest;
import com.example.ordermanagement.dto.response.PagedResponse;
import com.example.ordermanagement.dto.response.ProductResponse;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductService {
    ProductResponse createProduct(ProductRequest productRequest);
    ProductResponse updateProduct(Long id, ProductRequest productRequest);
    ProductResponse getProductById(Long id);
    ProductResponse getProductBySku(String sku);
    PagedResponse<ProductResponse> getAllProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active,
            Pageable pageable);
    void deleteProduct(Long id);
    void updateStock(Long id, int quantityChange);
}
