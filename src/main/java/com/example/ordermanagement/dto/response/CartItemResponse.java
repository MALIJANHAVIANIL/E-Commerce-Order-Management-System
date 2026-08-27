package com.example.ordermanagement.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemResponse {

    private Long id;

    private Long productId;

    private String productName;

    private String productSku;

    private String productImageUrl;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal subTotal;
}
