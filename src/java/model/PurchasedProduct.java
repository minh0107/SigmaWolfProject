/**
 * Date:2026/12/13
 * Description: DTO for products purchased in COMPLETED orders with review status
 */
package model;

import java.sql.Timestamp;

public class PurchasedProduct {

    private int productId;
    private int orderId;
    private String productName;
    private String color;
    private String storage;
    private String imageUrl;
    private Timestamp completedAt;
    private Review existingReview;

    public PurchasedProduct() {
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    public Review getExistingReview() {
        return existingReview;
    }

    public void setExistingReview(Review existingReview) {
        this.existingReview = existingReview;
    }
}
