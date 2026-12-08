package com.store.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor 
public class AddressResponseDto {
    private Long id;
    private Long userId;
    private String alias;
    private String recipientName;
    private String phone;
    private String street;
    private String extNumber;
    private String intNumber;
    private String neighborhood;
    private String city;
    private String state;
    private String zipCode;
    private String country;
}
