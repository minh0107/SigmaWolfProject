/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Model san pham
 */

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {

    private int productId;
    private int brandId;
    private int categoryId;
    private String brandName;
    private String categoryName;
    
    public String getBrandName() {
    return brandName;
}

public void setBrandName(String brandName) {
    this.brandName = brandName;
}

public String getCategoryName() {
    return categoryName;
}

public void setCategoryName(String categoryName) {
    this.categoryName = categoryName;
}

    private String productName;
    private String description;
    private String color;
    private String storage;

    private BigDecimal price;
    private BigDecimal originalPrice;

    private int stockQuantity;

    private String imageUrl;

    private boolean status;
    private LocalDateTime createdAt;
    private boolean featured;

    // Constructor mac dinh
    public Product() {
    }

    // Constructor day du
    public Product(int productId, int brandId, int categoryId,
                   String productName, String description,
                   String color, String storage,
                   BigDecimal price, BigDecimal originalPrice,
                   int stockQuantity, String imageUrl,
                   boolean status, LocalDateTime createdAt,
                   boolean featured) {

        this.productId = productId;
        this.brandId = brandId;
        this.categoryId = categoryId;
        this.productName = productName;
        this.description = description;
        this.color = color;
        this.storage = storage;
        this.price = price;
        this.originalPrice = originalPrice;
        this.stockQuantity = stockQuantity;
        this.imageUrl = imageUrl;
        this.status = status;
        this.createdAt = createdAt;
        this.featured = featured;
    }

    // Getters and Setters

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getBrandId() {
        return brandId;
    }

    public void setBrandId(int brandId) {
        this.brandId = brandId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getStorage() {
        return storage;
    }

    public void setStorage(String storage) {
        this.storage = storage;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", brandId=" + brandId +
                ", categoryId=" + categoryId +
                ", productName='" + productName + '\'' +
                ", description='" + description + '\'' +
                ", color='" + color + '\'' +
                ", storage='" + storage + '\'' +
                ", price=" + price +
                ", originalPrice=" + originalPrice +
                ", stockQuantity=" + stockQuantity +
                ", imageUrl='" + imageUrl + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", featured=" + featured +
                '}';
    }
}
