package com.store.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class UserUpdateDto {
    @Size(max = 50, message = "El nombre debe de tener 50 caracteres o menos")
    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @Size(max = 50, message = "Los apellidos debe de tener 50 caracteres o menos")
    @NotBlank(message = "Los apellidos son obligatorios")
    private String lastname;

    @Size(max = 30, message = "El nombre de usuario debe de tener 30 caracteres o menos")
    @NotBlank(message = "El nombre de usuario es obligatorio")
    private String username;

    @Size(max = 255, message = "El correo electronico debe de tener 255 caracteres o menos")
    @NotBlank(message = "El correo electronico es obligatorio")
    @Email(message = "El correo electronico no tiene un formato valido")
    private String email;

    @Size(max = 255, message = "La contraseña actual debe de tener 255 caracteres o menos")
    private String currentPassword;

    @Size(max = 255, message = "LA nueva contraseña debe de tener 255 caracteres o mas")
    private String newPassword;
}
