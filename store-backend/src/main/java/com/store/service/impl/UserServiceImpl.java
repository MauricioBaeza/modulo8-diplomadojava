package com.store.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.store.exception.AccountErrorException;
import com.store.exception.ResourceNotFoundException;
import com.store.model.dto.request.LoginRequestDto;
import com.store.model.dto.request.UserRegisterDto;
import com.store.model.dto.request.UserUpdateDto;
import com.store.model.dto.response.LoginResponseDto;
import com.store.model.dto.response.UserInfoResponseDto;
import com.store.model.entity.Cart;
import com.store.model.entity.Role;
import com.store.model.entity.User;
import com.store.model.entity.UserRole;
import com.store.repository.RoleRepository;
import com.store.repository.UserRepository;
import com.store.service.UserService;

import jakarta.transaction.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public LoginResponseDto createUser(UserRegisterDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new AccountErrorException("La cuenta ya esta registrada: " + dto.getEmail());
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new AccountErrorException("El nombre de usuario ya esta registrado: " + dto.getUsername());
        }
        User user = convertRegisterDtoToEntity(dto);

        String roleName = "CUSTOMER";
        Role role = roleRepository.findRoleByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el tipo de rol: " + roleName));

        UserRole uRole = new UserRole();
        uRole.setUser(user);
        uRole.setRole(role);

        Cart cart = new Cart();
        cart.setUser(user);

        user.setCart(cart);
        user.setUserRoles(List.of(uRole));

        // Un solo save() persiste User, Cart y UserRole en el orden SQL correct
        user = userRepository.save(user);
        return convertEntitytoLoginResponseDto(user);
    }

    @Override
    public LoginResponseDto loginUser(LoginRequestDto dto) {
        if (!userRepository.existsByEmail(dto.getEmail())) {
            throw new AccountErrorException("No existe una cuenta registrada con el email: " + dto.getEmail());
        }
        User user = userRepository.findByEmailAndPassword(dto.getEmail(), dto.getPassword())
                .orElseThrow(() -> new AccountErrorException("Problemas con las credenciales ingresadas"));
        return convertEntitytoLoginResponseDto(user);
    }

    @Override
    @Transactional
    public LoginResponseDto updateUserInfo(UserUpdateDto dto, Long idUser) {
        User user = userRepository.findById(idUser)
                .orElseThrow(() -> new AccountErrorException("No se encontro la informacion"));

        if (!user.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new AccountErrorException("Ese correo electronico ya esta registrado");
        }
        if (!user.getUsername().equals(dto.getUsername()) && userRepository.existsByUsername(dto.getUsername())) {
            throw new AccountErrorException("Ese nombre de usuario ya existe");
        }

        if (dto.getNewPassword() != null && !dto.getNewPassword().isBlank()) {
            if (dto.getCurrentPassword() == null || !user.getPassword().equals(dto.getCurrentPassword())) {
                throw new AccountErrorException("La contraseña actual es incorrecta");
            }
            user.setPassword(dto.getNewPassword());
        }

        user.setName(dto.getName());
        user.setLastname(dto.getLastname());
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUsername());

        user = userRepository.save(user);
        return convertEntitytoLoginResponseDto(user);
    }

    @Override
    public UserInfoResponseDto getInfoUser(Long idUser) {
        User user = userRepository.findById(idUser)
                .orElseThrow(() -> new AccountErrorException("No se encontro el usuario con id: " + idUser));
        return converEntityToUserInfoResponseDto(user);
    }

    private User convertRegisterDtoToEntity(UserRegisterDto dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setLastname(dto.getLastname());
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setEmail(dto.getEmail());
        user.setCart(new Cart());
        return user;
    }

    private LoginResponseDto convertEntitytoLoginResponseDto(User user) {
        LoginResponseDto dto = new LoginResponseDto();
        dto.setId(user.getUserId());
        dto.setEmail(user.getEmail());
        dto.setUsername(user.getUsername());
        List<String> roles = new ArrayList<>();
        for (UserRole role: user.getUserRoles()) {
            roles.add(role.getRole().getName());
        }
        dto.setRoles(roles);
        return dto;
    }

    private UserInfoResponseDto converEntityToUserInfoResponseDto(User user) {
        UserInfoResponseDto dto = new UserInfoResponseDto();
        dto.setId(user.getUserId());
        dto.setName(user.getName());
        dto.setLastname(user.getLastname());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRoles(user.getUserRoles().stream().map(r -> r.getRole().getName()).toList());
        return dto;
    }
}