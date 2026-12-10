package com.chaching.caching.controllers;

import com.chaching.caching.dto.ApiResponse;
import com.chaching.caching.dto.ProductRequestDto;
import com.chaching.caching.dto.ProductResponseDto;
import com.chaching.caching.models.Product;
import com.chaching.caching.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URI;
import java.util.List;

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
    public ResponseEntity<ApiResponse<ProductResponseDto>> getProductById(@PathVariable Long productId){
        ProductResponseDto product = productService.getProductById(productId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .eTag("\"" + product.getVersion() + "\"")
                .body(new ApiResponse<>(true, product));
    }
    @PutMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> updateProduct(
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequestDto requestDto) {
        if (ifMatch == null) {
            return ResponseEntity.status(HttpStatus.PRECONDITION_REQUIRED).build();
        }
        ProductResponseDto currentProduct = productService.getProductById(productId);
        String currentEtag = "\"" + currentProduct.getVersion() + "\"";
        if (!ifMatch.equals(currentEtag)) {
            return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED).build();
        }
        ProductResponseDto updated = productService.updateProduct(productId, requestDto);
        return ResponseEntity.ok()
                .eTag("\"" + updated.getVersion() + "\"")
                .body(new ApiResponse<>(true, updated));
    }
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<ProductResponseDto>>> getAllProducts(){
        List<ProductResponseDto> products = productService.getAllProducts();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .body(new ApiResponse<>(true, products));
    }
}
