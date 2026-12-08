package com.store.model.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductCartResponseDto {
    private Long productId;
    private String productName;
    private String imageUrl;
    private Integer quantity;
    private Double price;
    private Double subtotal;
}