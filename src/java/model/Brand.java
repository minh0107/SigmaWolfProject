/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Model hang dien thoai
 */

public class Brand {

    private int brandId;
    private String brandName;
    private String logo;
    private String description;
    private boolean status;

    // Constructor mac dinh
    public Brand() {
    }

    // Constructor day du
    public Brand(int brandId, String brandName,
                 String logo, String description,
                 boolean status) {

        this.brandId = brandId;
        this.brandName = brandName;
        this.logo = logo;
        this.description = description;
        this.status = status;
    }

    // Getters and Setters

    public int getBrandId() {
        return brandId;
    }

    public void setBrandId(int brandId) {
        this.brandId = brandId;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Brand{" +
                "brandId=" + brandId +
                ", brandName='" + brandName + '\'' +
                ", logo='" + logo + '\'' +
                ", description='" + description + '\'' +
                ", status=" + status +
                '}';
    }
}
