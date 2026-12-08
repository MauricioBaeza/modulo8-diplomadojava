package com.store.model.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemRequestDto {
    @Positive(message = "El id del producto debe de ser mayor a 0")
    @NotNull(message = "El id del producto es obligatorio")
    private Long productId;

    @Positive(message = "La cantidad del producto debe de ser mayor a 0")
    @NotNull(message = "La cantidad del producto es obligatoria")
    private Integer amount;
}