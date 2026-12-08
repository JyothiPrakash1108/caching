package com.chaching.caching.mapper;

import com.chaching.caching.dto.ProductResponseDto;
import com.chaching.caching.models.Product;

public class ProductMapper {
    public static ProductResponseDto toProductResponseDto(Product product){
        ProductResponseDto productResponseDto = new ProductResponseDto();
        productResponseDto.setProduct_id(product.getProduct_id());
        productResponseDto.setName(product.getName());
        productResponseDto.setPrice(product.getPrice());
        productResponseDto.setDescription(product.getDescription());
        return productResponseDto;
    }
}
