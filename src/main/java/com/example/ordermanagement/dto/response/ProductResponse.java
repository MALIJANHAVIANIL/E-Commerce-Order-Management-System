package com.example.ordermanagement.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    private String sku;

    private CategoryResponse category;

    private String brand;

    private Integer quantity;

    private String imageUrl;

    private boolean active;

    private LocalDateTime createdAt;
}
