package com.chaching.caching.mapper;

import com.chaching.caching.dto.ProductResponseDto;
import com.chaching.caching.models.Product;

import java.util.List;

public class ProductMapper {
    public static List<ProductResponseDto> toProductResponseDtoList(List<Product> products){
        return products.stream()
                .map(ProductMapper::toProductResponseDto)
                .toList();
    }

    public static ProductResponseDto toProductResponseDto(Product product){
        ProductResponseDto productResponseDto = new ProductResponseDto();
        productResponseDto.setProduct_id(product.getProduct_id());
        productResponseDto.setName(product.getName());
        productResponseDto.setPrice(product.getPrice());
        productResponseDto.setVersion(product.getVersion());
        productResponseDto.setDescription(product.getDescription());
        return productResponseDto;
    }
}
