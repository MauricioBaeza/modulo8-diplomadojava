package com.store.service.impl;

import com.store.exception.AccessDeniedException;
import com.store.exception.ResourceNotFoundException;
import com.store.model.dto.request.ProductRequestDto;
import com.store.model.dto.response.ProductResponseDto;
import com.store.model.entity.Category;
import com.store.model.entity.Product;
import com.store.model.entity.User;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public Page<ProductResponseDto> findAll(int page, int size) {
        Page<Product> products = productRepository.findAll(PageRequest.of(page, size));
        return products.map(this::convertEntityToResponseDto);
        /*Page<ProductResponseDto> dtoList = products.map(p -> {
            return convertEntityToResponseDto(p);
        });
         */
    }

    public ProductResponseDto findById(Long idProduct) {
        Product product = productRepository.findById(idProduct).orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + idProduct));
        return convertEntityToResponseDto(product);
    }

    public Page<ProductResponseDto> findByCategoryName(String nameCategory, int page, int size) {
        Page<Product> products = productRepository.findByCategoryName(nameCategory, PageRequest.of(page, size));
        return products.map(this::convertEntityToResponseDto);
    }

    public Page<ProductResponseDto> findByUserId(Long sellerId, int page, int size) {
        Page<Product> products = productRepository.findByUserUserId(sellerId, PageRequest.of(page, size));
        return products.map(this::convertEntityToResponseDto);
    }

    public Page<ProductResponseDto> findByNameContaining(String cadena, int page, int size) {
        Page<Product> products = productRepository.findByNameContainingIgnoreCase(cadena, PageRequest.of(page, size));
        return products.map(this::convertEntityToResponseDto);
    }

    @Transactional
    public ProductResponseDto createProduct(ProductRequestDto dto, User authenticatedUser) {
        Product product = convertRequestDtoToEntity(dto, authenticatedUser);
        Product savedProduct = productRepository.save(product);
        return convertEntityToResponseDto(savedProduct);
    }

    @Transactional
    public ProductResponseDto updateProduct(Long idProduct, ProductRequestDto dto, User authenticatedUser) {
        Product product = productRepository.findById(idProduct).orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + idProduct));
        if (!product.getUser().getUserId().equals(authenticatedUser.getUserId())) {
            throw new AccessDeniedException("No tienes permisos para actualizar este producto.");
        }
        updateProductFields(product, dto, authenticatedUser);
        return convertEntityToResponseDto(product);
    }

    /// Codigos converter de entity a dto y de dto a entity
    private ProductResponseDto convertEntityToResponseDto(Product product) {
        return new ProductResponseDto(product.getProductId(), product.getName(),
                product.getPrice(), product.getStock(), product.getDescription(), product.getImageUrl());
    }

    private Product convertRequestDtoToEntity(ProductRequestDto dto, User authenticatedUser) {
        Product product = new Product();
        updateProductFields(product, dto, authenticatedUser);
        return product;
    }

    // cargamos las propiedades del producto con los datos del dto y el usuario autenticado
    private void updateProductFields(Product product, ProductRequestDto dto, User authenticatedUser) {
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setDescription(dto.getDescription());
        product.setImageUrl(dto.getImageUrl());
        product.setUser(authenticatedUser);

        Category category = categoryRepository.findById(dto.getCategoryId()).orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada con id: " + dto.getCategoryId()));
        product.setCategory(category);
    }

}
