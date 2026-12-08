package com.store.model.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter
@Builder 
@AllArgsConstructor 
@NoArgsConstructor 
public class UserInfoResponseDto {
    private Long id;
    private String name;
    private String lastname;
    private String username;
    private String email;
    private List<String> roles;
}
