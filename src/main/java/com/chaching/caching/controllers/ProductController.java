package com.chaching.caching.controllers;

import com.chaching.caching.dto.ApiResponse;
import com.chaching.caching.dto.ProductRequestDto;
import com.chaching.caching.dto.ProductResponseDto;
import com.chaching.caching.models.Product;
import com.chaching.caching.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URI;

@RestController
@RequestMapping("/api")
public class ProductController {
    private ProductService productService;
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    @PostMapping("/products")
    public ResponseEntity<ApiResponse<ProductResponseDto>> createProduct(@Valid @RequestBody ProductRequestDto productRequestDto){
        ProductResponseDto savedProduct = productService.createProduct(productRequestDto);
        URI uri = URI.create("/api/products/"+savedProduct.getProduct_id());
        return ResponseEntity.created(uri).body(new ApiResponse(true,savedProduct));
    }
    @GetMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> getProdcut(@PathVariable Long productId){
        ProductResponseDto product = productService.getProductById(productId);
        return ResponseEntity.ok(new ApiResponse(true,product));
    }
}
