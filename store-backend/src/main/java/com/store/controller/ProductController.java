package com.store.controller;

import com.store.model.dto.response.ProductResponseDto;
import com.store.service.impl.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public ResponseEntity<Page<ProductResponseDto>> findAllProducts(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(productService.findAll(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponseDto>> findProductsByNameContaining(@RequestParam(required = false) String name,
                                                                       @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        if (name == null || name.isBlank()) {
            return ResponseEntity.ok(productService.findAll(page, size));
        }
        return ResponseEntity.ok(productService.findByNameContaining(name.trim(), page, size));
    }

    @GetMapping("/category")
    public ResponseEntity<Page<ProductResponseDto>> findProductsByCategoryName(@RequestParam(required = false) String name,
                                                                               @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        if (name == null || name.isBlank()) {
            return ResponseEntity.ok(productService.findAll(page, size));
        }
        return ResponseEntity.ok(productService.findByCategoryName(name, page, size));
    }

    @GetMapping("/{idProduct}")
    public ResponseEntity<ProductResponseDto> findProductById(@PathVariable Long idProduct) {
        ProductResponseDto product = productService.findById(idProduct);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }

    @GetMapping("/seller/{idSeller}")
    public ResponseEntity<Page<ProductResponseDto>> findProductsBySellerId(@PathVariable Long idSeller, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(productService.findByUserId(idSeller, page, size));
    }

}
