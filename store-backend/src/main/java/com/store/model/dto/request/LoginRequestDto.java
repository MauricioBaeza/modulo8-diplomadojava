package com.store.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class LoginRequestDto {
    @Size(max = 255, message = "El correo debe de tener 255 caracteres o menos")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Correo invalido")
    public String email;
    
    @Size(max = 255, message = "La contraseña debe de tener 255 caracteres o menos")
    @NotBlank(message = "La contraseña es obligatoria")
    public String password;
}
