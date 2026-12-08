package com.store.model.dto.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Setter 
@Getter 
public class LoginResponseDto {
    public Long id;
    public String email;
    public List<String> roles;
    public String username;
}