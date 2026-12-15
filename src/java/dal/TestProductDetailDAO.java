/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Test DAO chi tiet san pham
 */

import model.Product;
import model.Image;

import java.util.List;

public class TestProductDetailDAO {

    public static void main(String[] args) {

        ProductDAO productDAO = new ProductDAO();
        ImageDAO imageDAO = new ImageDAO();

        int productId = 12;

        try {

            System.out.println("===== TEST PRODUCT DETAIL =====");

            // 1. Thong tin san pham
            Product product =
                    productDAO.getProductById(productId);

            if (product == null) {
                System.out.println("Khong tim thay san pham.");
                return;
            }

            System.out.println("\n1. PRODUCT:");
            System.out.println(product);

            // 2. Cac mau cung dung luong
            System.out.println("\n2. COLOR VARIANTS:");

            List<Product> colors =
                    productDAO.getVariants(
                        product.getBrandId(),
                        product.getProductName(),
                        product.getStorage()
                    );

            for (Product p : colors) {
                System.out.println(
                    p.getProductId() + " - "
                    + p.getColor() + " - "
                    + p.getStockQuantity()
                );
            }

            // 3. Cac dung luong
            System.out.println("\n3. STORAGE VARIANTS:");

            List<Product> storages =
                    productDAO.getStorageVariants(
                        product.getBrandId(),
                        product.getProductName()
                    );

            for (Product p : storages) {
                System.out.println(
                    p.getProductId() + " - "
                    + p.getStorage()
                );
            }

            // 4. Album anh
            System.out.println("\n4. PRODUCT IMAGES:");

            List<Image> images =
                    imageDAO.getProductImages(productId);

            for (Image image : images) {
                System.out.println(
                    image.getImageUrl()
                );
            }

            System.out.println(
                "\n===== TEST HOAN TAT ====="
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
