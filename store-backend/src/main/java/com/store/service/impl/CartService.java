package com.store.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.store.exception.ResourceNotFoundException;
import com.store.model.dto.request.CartItemUpdateDto;
import com.store.model.dto.response.CartResponseDto;
import com.store.model.dto.response.ProductCartResponseDto;
import com.store.model.entity.Cart;
import com.store.model.entity.Product;
import com.store.model.entity.ProductCart;
import com.store.repository.CartRepository;
import com.store.repository.ProductCartRepository;
import com.store.repository.ProductRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class CartService {
    private final CartRepository cartRepository;
    private final ProductCartRepository productCartRepository;
    private final ProductRepository productRepository;

    public CartResponseDto getCartByUserId(Long userId) {
        Cart cart = getCartEntity(userId);
        return convertEntityToDto(cart);
    }

    @Transactional
    public CartResponseDto addToCart(Long userId, Long productId, Integer amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        Cart cart = getCartEntity(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el producto con el id: " + productId));

        Optional<ProductCart> existingItem = productCartRepository
                .findByCart_CartIdAndProduct_ProductId(cart.getCartId(), productId);

        ProductCart productCart;
        int newAmount;

        if (existingItem.isPresent()) {
            productCart = existingItem.get();
            newAmount = productCart.getAmount() + amount;
        } else {
            productCart = new ProductCart();
            productCart.setCart(cart);
            productCart.setProduct(product);
            newAmount = amount;
        }

        if (newAmount > product.getStock()) {
            throw new IllegalArgumentException("Stock insuficiente. Disponible: " + product.getStock());
        }

        productCart.setAmount(newAmount);
        productCartRepository.save(productCart);

        return convertEntityToDto(cart);
    }

    @Transactional
    public CartResponseDto updateProductAmount(Long userId, Long productId, CartItemUpdateDto item) {
        Cart cart = getCartEntity(userId);
        ProductCart productCart = productCartRepository
                .findByCart_CartIdAndProduct_ProductId(cart.getCartId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("El producto no se encuentra en el carrito"));

        Integer amount = item.getAmount();
        if (amount == null || amount <= 0) {
            productCartRepository.delete(productCart);
        } else {
            Product product = productCart.getProduct();
            if (amount > product.getStock()) {
                throw new IllegalArgumentException("Stock insuficiente. Disponible: " + product.getStock());
            }
            productCart.setAmount(amount);
            productCartRepository.save(productCart);
        }

        return convertEntityToDto(cart);
    }

    @Transactional
    public CartResponseDto removeProductFromCart(Long userId, Long productId) {
        Cart cart = getCartEntity(userId);
        ProductCart productCart = productCartRepository
                .findByCart_CartIdAndProduct_ProductId(cart.getCartId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("El producto no se encuentra en el carrito"));

        productCartRepository.delete(productCart);
        return convertEntityToDto(cart);
    }

    @Transactional
    public CartResponseDto clearCart(Long userId) {
        Cart cart = getCartEntity(userId);
        productCartRepository.deleteByCart_CartId(cart.getCartId());
        return convertEntityToDto(cart);
    }

    private Cart getCartEntity(Long userId) {
        return cartRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el carrito del usuario con el id: " + userId));
    }

    private CartResponseDto convertEntityToDto(Cart cart) {
        CartResponseDto dto = new CartResponseDto();
        dto.setCartId(cart.getCartId());
        dto.setUserId(cart.getUser().getUserId());

        List<ProductCartResponseDto> productsCart = productCartRepository.findByCart_CartId(cart.getCartId())
                .stream()
                .map(productsC -> {
                    ProductCartResponseDto dtoProductC = new ProductCartResponseDto();
                    dtoProductC.setProductId(productsC.getProduct().getProductId());
                    dtoProductC.setProductName(productsC.getProduct().getName());
                    dtoProductC.setImageUrl(productsC.getProduct().getImageUrl());
                    dtoProductC.setQuantity(productsC.getAmount());
                    dtoProductC.setPrice(productsC.getProduct().getPrice());
                    double subtotal = productsC.getProduct().getPrice() * productsC.getAmount();
                    dtoProductC.setSubtotal(subtotal);
                    return dtoProductC;
                })
                .toList();

        dto.setProductsCart(productsCart);
        return dto;
    }
}

