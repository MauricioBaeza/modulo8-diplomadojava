package com.store.controller;

import com.store.model.dto.request.CategoryRequestDto;
import com.store.model.dto.response.CategoryResponseDto;
import com.store.service.impl.CategoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public ResponseEntity<List<CategoryResponseDto>> finAllCategories() {
        List<CategoryResponseDto> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{idCategory}")
    public ResponseEntity<CategoryResponseDto> findCategoryById(@PathVariable Long idCategory) {
        CategoryResponseDto category = categoryService.getCategoryById(idCategory);
        if (category == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(category);
    }

    @PostMapping("/create-category/{idUser}")
    public ResponseEntity<CategoryResponseDto> saveCategory(@RequestBody @Valid CategoryRequestDto dto, @PathVariable Long idUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.saveCategory(dto, idUser));
    }

    @PutMapping("/update-category/{idUser}/{idCategory}")
    public ResponseEntity<CategoryResponseDto> updateCategory(@RequestBody @Valid CategoryRequestDto dto, @PathVariable Long idUser, @PathVariable Long idCategory) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(categoryService.updateCategory(dto, idUser, idCategory));
    }

}