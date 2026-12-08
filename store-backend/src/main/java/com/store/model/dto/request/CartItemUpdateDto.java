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
public class CartItemUpdateDto {
    @Positive(message = "La cantidad del producto debe de ser mayor a 0")
    @NotNull(message = "La cantidad del producto es obligatoria")
    private Integer amount;
}