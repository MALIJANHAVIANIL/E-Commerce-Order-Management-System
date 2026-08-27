package com.example.ordermanagement.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartResponse {

    private Long id;

    private Long userId;

    @Builder.Default
    private List<CartItemResponse> items = new ArrayList<>();

    private BigDecimal totalPrice;

    private Integer totalItems;
}
