package com.store.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductRequestDto {
    @Size(max = 200, message = "El nombre debe de tener 200 caracteres o menos")
    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio minimo debe de ser mayor o igual a 0")
    @Digits(integer = 8, fraction = 2, message = "El precio debe de tener maximo 8 enteros y 2 decimales")
    private Double price;

    @PositiveOrZero(message = "El stock debe de ser mayor o igual a 0")
    @NotNull(message = "El stock es obligatorio")
    private Integer stock;

    @NotNull(message = "La categoria es obligatoria")
    @Positive(message = "El identificador de la categoria debe de ser positivo")
    private Long categoryId;

    @NotNull(message = "El usuario debe de ser obligatorio")
    @Positive(message = "El identificador del usuario debe de ser positivo")
    private Long userId;

    private String description;

    @Size(max = 200, message = "Url de la imagen debe de tener 200 caracteres o menos")
    private String imageUrl;
}