package com.store.service;

import com.store.model.dto.request.LoginRequestDto;
import com.store.model.dto.request.UserRegisterDto;
import com.store.model.dto.request.UserUpdateDto;
import com.store.model.dto.response.LoginResponseDto;
import com.store.model.dto.response.UserInfoResponseDto;

public interface UserService {
    LoginResponseDto createUser(UserRegisterDto dto);
    LoginResponseDto loginUser(LoginRequestDto dto);
    LoginResponseDto updateUserInfo(UserUpdateDto dto, Long idUser);
    UserInfoResponseDto getInfoUser(Long idUser);
}