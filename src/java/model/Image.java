/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Model hinh anh
 */

import java.time.LocalDateTime;

public class Image {

    private int imageId;
    private Integer productId;
    private Integer userId;

    private String imageUrl;
    private String imageType;

    private int displayOrder;
    private boolean status;
    private LocalDateTime createdAt;

    // Constructor mac dinh
    public Image() {
    }

    // Constructor day du
    public Image(int imageId, Integer productId, Integer userId,
                 String imageUrl, String imageType,
                 int displayOrder, boolean status,
                 LocalDateTime createdAt) {

        this.imageId = imageId;
        this.productId = productId;
        this.userId = userId;
        this.imageUrl = imageUrl;
        this.imageType = imageType;
        this.displayOrder = displayOrder;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters

    public int getImageId() {
        return imageId;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImageType() {
        return imageType;
    }

    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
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

    @Override
    public String toString() {
        return "Image{" +
                "imageId=" + imageId +
                ", productId=" + productId +
                ", userId=" + userId +
                ", imageUrl='" + imageUrl + '\'' +
                ", imageType='" + imageType + '\'' +
                ", displayOrder=" + displayOrder +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}