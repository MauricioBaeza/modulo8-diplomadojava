package com.store.model.dto.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartResponseDto {
    private Long cartId;
    private Long userId;
    private List<ProductCartResponseDto> productsCart;
}
