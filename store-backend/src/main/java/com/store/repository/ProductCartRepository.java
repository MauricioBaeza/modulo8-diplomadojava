package com.store.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.model.entity.ProductCart;

public interface ProductCartRepository extends JpaRepository<ProductCart, Long> {
    List<ProductCart> findByCart_CartId(Long cartId);

    Optional<ProductCart> findByCart_CartIdAndProduct_ProductId(Long cartId, Long productId);

    void deleteByCart_CartId(Long cartId);
}