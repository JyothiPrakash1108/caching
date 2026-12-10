package com.chaching.caching.dto;

public class ProductResponseDto {
    private Long product_id;
    private String name;
    private int price;
    private String description;
    private Long version;
    public ProductResponseDto() {
    }

    public ProductResponseDto(Long product_id, String name, int price, String description) {
        this.product_id = product_id;
        this.name = name;
        this.price = price;
        this.description = description;
    }

    public Long getProduct_id() {
        return product_id;
    }

    public void setProduct_id(Long product_id) {
        this.product_id = product_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
