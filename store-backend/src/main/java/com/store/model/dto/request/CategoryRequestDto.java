package com.store.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor 
@NoArgsConstructor
@Getter 
@Setter 
public class CategoryRequestDto {
    @Size(max = 50, message = "Nombre debe de tener 50 caracteres o menos")
    @NotBlank(message = "Nombre debe de venir")
    private String name;

    @Size(max = 150, message = "Descripcion debe de tener 150 caracteres o menos")
    private String description;
    
    @Size(max = 20, message = "Codigo debe de tener 20 caracteres o menos")
    private String code;   
}