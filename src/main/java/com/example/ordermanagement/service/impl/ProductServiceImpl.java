package com.example.ordermanagement.service.impl;

import com.example.ordermanagement.dto.request.ProductRequest;
import com.example.ordermanagement.dto.response.CategoryResponse;
import com.example.ordermanagement.dto.response.PagedResponse;
import com.example.ordermanagement.dto.response.ProductResponse;
import com.example.ordermanagement.entity.Category;
import com.example.ordermanagement.entity.Product;
import com.example.ordermanagement.exception.BadRequestException;
import com.example.ordermanagement.exception.InsufficientStockException;
import com.example.ordermanagement.exception.ResourceNotFoundException;
import com.example.ordermanagement.repository.CategoryRepository;
import com.example.ordermanagement.repository.ProductRepository;
import com.example.ordermanagement.service.ProductService;
import com.example.ordermanagement.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(ProductRequest productRequest) {
        if (productRepository.existsBySku(productRequest.getSku())) {
            throw new BadRequestException("Product with SKU '" + productRequest.getSku() + "' already exists");
        }

        Category category = categoryRepository.findById(productRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productRequest.getCategoryId()));

        Product product = Product.builder()
                .name(productRequest.getName())
                .description(productRequest.getDescription())
                .price(productRequest.getPrice())
                .sku(productRequest.getSku())
                .category(category)
                .brand(productRequest.getBrand())
                .quantity(productRequest.getQuantity())
                .imageUrl(productRequest.getImageUrl())
                .active(productRequest.isActive())
                .build();

        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        if (!product.getSku().equalsIgnoreCase(productRequest.getSku()) &&
                productRepository.existsBySku(productRequest.getSku())) {
            throw new BadRequestException("Product with SKU '" + productRequest.getSku() + "' already exists");
        }

        Category category = categoryRepository.findById(productRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productRequest.getCategoryId()));

        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setSku(productRequest.getSku());
        product.setCategory(category);
        product.setBrand(productRequest.getBrand());
        product.setQuantity(productRequest.getQuantity());
        product.setImageUrl(productRequest.getImageUrl());
        product.setActive(productRequest.isActive());

        Product updated = productRepository.save(product);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#id")
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return mapToResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "sku", sku));
        return mapToResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getAllProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active,
            Pageable pageable) {

        Specification<Product> spec = ProductSpecification.filterProducts(
                keyword, categoryId, minPrice, maxPrice, active);

        Page<Product> page = productRepository.findAll(spec, pageable);
        Page<ProductResponse> dtoPage = page.map(this::mapToResponse);

        return PagedResponse.from(dtoPage);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        productRepository.delete(product);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void updateStock(Long id, int quantityChange) {
        Product product = productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        int newQuantity = product.getQuantity() + quantityChange;
        if (newQuantity < 0) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }

        product.setQuantity(newQuantity);
        productRepository.save(product);
    }

    private ProductResponse mapToResponse(Product product) {
        CategoryResponse categoryResponse = null;
        if (product.getCategory() != null) {
            categoryResponse = CategoryResponse.builder()
                    .id(product.getCategory().getId())
                    .name(product.getCategory().getName())
                    .description(product.getCategory().getDescription())
                    .active(product.getCategory().isActive())
                    .build();
        }

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .sku(product.getSku())
                .category(categoryResponse)
                .brand(product.getBrand())
                .quantity(product.getQuantity())
                .imageUrl(product.getImageUrl())
                .active(product.isActive())
                .createdAt(product.getCreatedAt())
                .build();
    }
}
