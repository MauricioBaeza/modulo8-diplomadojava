package com.store.service.impl;

import com.store.exception.AccessDeniedException;
import com.store.exception.AccountErrorException;
import com.store.exception.ResourceNotFoundException;
import com.store.model.dto.request.CategoryRequestDto;
import com.store.model.dto.response.CategoryResponseDto;
import com.store.model.entity.Category;
import com.store.model.entity.User;
import com.store.repository.CategoryRepository;
import com.store.repository.UserRepository;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryResponseDto getCategoryById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("No se encontro la categoria con id: " + categoryId));
        return convertEntityToDto(category);
    }

    public List<CategoryResponseDto> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream().map(this::convertEntityToDto).toList();
    }

    public CategoryResponseDto saveCategory(CategoryRequestDto dto, Long idUser) {
        validationAdmin(idUser);

        Category category = new Category();
        
        updateFieldsCategory(category, dto);
        category = categoryRepository.save(category);
        return convertEntityToDto(category);    
    }

    public CategoryResponseDto updateCategory(CategoryRequestDto dto, Long idUser, Long idCategory) {
        validationAdmin(idUser);

        Category category = categoryRepository.findById(idCategory).orElseThrow(() -> new ResourceNotFoundException("No existe la categoria con id: " + idCategory));

        updateFieldsCategory(category, dto);
        category = categoryRepository.save(category);
        return convertEntityToDto(category);
    } 

    private CategoryResponseDto convertEntityToDto(Category category) {
        return new CategoryResponseDto(category.getCategoryId(), category.getName(), category.getDescription(), category.getCode());
    }

    private void validationAdmin(Long idUser) {
        User user = userRepository.findById(idUser).orElseThrow(() -> new AccountErrorException("No se encontro el usuario con id: " + idUser));
        boolean isAdmin = user.getUserRoles().stream().anyMatch(r -> r.getRole().getName().equals("ADMIN"));
        if (!isAdmin) {
            throw new AccessDeniedException("No tienes permisos para administrar la categoria");
        }
    }

    private void updateFieldsCategory(Category category, CategoryRequestDto dto) {
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setCode(dto.getCode());
    }

}
