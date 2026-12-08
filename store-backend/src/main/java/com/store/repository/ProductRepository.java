package com.store.repository;

import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.store.model.entity.Product;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // Rutas publicas donde los usuarios pueden consultar la informacion de los
    // productos.
    Page<Product> findByCategoryName(String nameCategory, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCase(@NonNull String cadena, Pageable pageable);

    Page<Product> findByUserUserId(@NonNull Long sellerId, Pageable pageable);

    Optional<Product> findByProductId(@NonNull Long productId);

    Page<Product> findAll(@NonNull Pageable pageable);

    Page<Product> findByIsActiveTrue(Pageable pageable);

    // Rutas para actualizacion de productos
    Optional<Product> findByProductIdAndUserUserId(@NonNull Long productId, @NonNull Long userId);

    boolean existsByProductIdAndUserUserId(@NonNull Long productId, @NonNull Long userId);
}