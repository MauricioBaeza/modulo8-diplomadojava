package com.store.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.store.model.dto.request.LoginRequestDto;
import com.store.model.dto.request.UserRegisterDto;
import com.store.model.dto.request.UserUpdateDto;
import com.store.model.dto.response.LoginResponseDto;
import com.store.model.dto.response.UserInfoResponseDto;
import com.store.service.UserService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/auth")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    // Post (login, createAccount)
    // Put (Actualizacion informacion)
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody @Valid LoginRequestDto dto) {
        return ResponseEntity.ok(userService.loginUser(dto));
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponseDto> registerUser(@RequestBody @Valid UserRegisterDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    @PutMapping("/{idUser}")
    public ResponseEntity<Void> updateUser(@RequestBody @Valid UserUpdateDto dto, @PathVariable Long idUser) {
        userService.updateUserInfo(dto, idUser);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{idUser}")
    public ResponseEntity<UserInfoResponseDto> getInfoUser(@PathVariable Long idUser) {
        return ResponseEntity.ok(userService.getInfoUser(idUser));
    }
    
}
