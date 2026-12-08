package com.store.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor 
public class AddressRequestDto {
    @Size(max = 30, message = "Alias debe de tener 30 caracteres o menos")
    private String alias;

    @Size(max = 100, message = "Nombre del destinatario debe de tener 100 caracteres o menos")
    @NotBlank(message = "Nombre del destinarario es obligatorio")
    private String recipientName;

    @Size(max = 20, message = "Telefono debe de tener 20 caracteres o menos")
    @NotBlank(message = "Telefono es obligatorio")
    private String phone;

    @Size(max = 150, message = "Calle debe de tener 150 o menos")
    @NotBlank(message = "Calle es obligatorio")
    private String street;

    @Size(max = 10, message =  "Numero exterior debe de tener 10 caracteres o menos")
    @NotBlank(message = "Numero exterior es obligatorio")
    private String extNumber;

    @Size(max = 10, message = "Numero interior debe de tener 10 caracteres o menos")
    @NotBlank(message = "Numero interior es obligatorio")
    private String intNumber;

    @Size(max = 100, message = "Colonia debe de tener 100 caracteres o menos")
    @NotBlank(message = "Colonia es obligatorio")
    private String neighborhood;

    @Size(max = 100, message = "Ciudad debe de tener 100 caracteres o menos")
    @NotBlank(message = "Ciudad es obligatorio")
    private String city;

    @Size(max = 100, message = "Estado debe de tener 100 caracteres o menos")
    @NotBlank(message = "Estado es obligatorio")
    private String state;

    @Size(max = 10, message = "Codigo postal debe de tener 10 caracteres o menos")
    @NotBlank(message = "Codigo postal es obligatorio")
    private String zipCode;
    
    @Size(max = 60, message = "Pais debe de tener 60 caracteres o menos")
    @NotBlank(message = "Pais es obligatorio")
    private String country;
}
