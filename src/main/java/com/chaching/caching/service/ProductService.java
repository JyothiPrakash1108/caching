package com.chaching.caching.service;

import com.chaching.caching.dto.ProductRequestDto;
import com.chaching.caching.dto.ProductResponseDto;
import com.chaching.caching.mapper.ProductMapper;
import com.chaching.caching.models.Product;
import com.chaching.caching.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {
    private ProductRepository productRepository;
    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    public ProductResponseDto createProduct(ProductRequestDto requestDto){
        Product product = new Product();
        product.setName(requestDto.getName());
        product.setDescription(requestDto.getDescription());
        product.setPrice(requestDto.getPrice());
        Product saved = productRepository.save(product);
        return ProductMapper.toProductResponseDto(saved);
    }
    public ProductResponseDto getProductById(Long productId){
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return ProductMapper.toProductResponseDto(product);
    }
    public ProductResponseDto updateProduct(Long productId, ProductRequestDto requestDto){
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        product.setName(requestDto.getName());
        product.setDescription(requestDto.getDescription());
        product.setPrice(requestDto.getPrice());
        return ProductMapper.toProductResponseDto(productRepository.save(product));
    }
    public List<ProductResponseDto> getAllProducts(){
        List<Product> products = productRepository.findAll();
        return ProductMapper.toProductResponseDtoList(products);
    }
}