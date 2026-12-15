/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Test crud san pham
 */

import model.Product;
import java.math.BigDecimal;

public class TestProductCRUD {

    public static void main(String[] args) {

        ProductDAO dao = new ProductDAO();

        try {
            System.out.println("===== TEST CRUD PRODUCT =====");

            // CREATE
            System.out.println("\n1. CREATE PRODUCT");

            String testName = "CRUD Test "
                    + System.currentTimeMillis();

            Product newProduct = new Product();

            newProduct.setBrandId(1);       // Apple
            newProduct.setCategoryId(4);    // Pho thong
            newProduct.setProductName(testName);
            newProduct.setDescription(
                "San pham duoc tao de kiem thu CRUD."
            );
            newProduct.setColor("Den");
            newProduct.setStorage("128GB");

            newProduct.setPrice(
                new BigDecimal("10000000")
            );

            newProduct.setOriginalPrice(
                new BigDecimal("12000000")
            );

            newProduct.setStockQuantity(10);
            newProduct.setImageUrl(
                "assets/products/test.png"
            );

            newProduct.setStatus(true);
            newProduct.setFeatured(false);

            int productId = dao.insertProduct(newProduct);

            if (productId <= 0) {
                System.out.println("Them san pham that bai!");
                return;
            }

            System.out.println("Them thanh cong!");
            System.out.println("Product ID: " + productId);


            // READ
            System.out.println("\n2. READ PRODUCT");

            Product product = dao.getProductById(productId);

            if (product == null) {
                System.out.println("Khong tim thay san pham!");
                return;
            }

            System.out.println(product);


            // UPDATE
            System.out.println("\n3. UPDATE PRODUCT");

            product.setDescription(
                "Mo ta da duoc cap nhat."
            );

            product.setPrice(
                new BigDecimal("9500000")
            );

            product.setOriginalPrice(
                new BigDecimal("11500000")
            );

            boolean updated = dao.updateProduct(product);

            System.out.println(
                updated ? "Cap nhat thanh cong!"
                        : "Cap nhat that bai!"
            );


            // UPDATE STOCK
            System.out.println("\n4. UPDATE STOCK");

            boolean stockUpdated =
                    dao.updateStock(productId, 25);

            System.out.println(
                stockUpdated
                    ? "Cap nhat ton kho thanh cong!"
                    : "Cap nhat ton kho that bai!"
            );


            // UPDATE FEATURED
            System.out.println("\n5. UPDATE FEATURED");

            boolean featuredUpdated =
                    dao.updateFeatured(productId, true);

            System.out.println(
                featuredUpdated
                    ? "Bat san pham noi bat thanh cong!"
                    : "Cap nhat san pham noi bat that bai!"
            );


            // DEACTIVATE
            System.out.println("\n6. DEACTIVATE PRODUCT");

            boolean deactivated =
                    dao.updateStatus(productId, false);

            System.out.println(
                deactivated
                    ? "An san pham thanh cong!"
                    : "An san pham that bai!"
            );


            // VERIFY
            System.out.println("\n7. VERIFY PRODUCT");

            Product result = dao.getProductById(productId);

            System.out.println(result);

            if (result != null && !result.isStatus()) {
                System.out.println("San pham da duoc an thanh cong.");
            }


            // ACTIVATE
            System.out.println("\n8. ACTIVATE PRODUCT");

            boolean activated =
                    dao.updateStatus(productId, true);

            System.out.println(
                activated
                    ? "Hien san pham thanh cong!"
                    : "Hien san pham that bai!"
            );


            // FINAL CHECK
            System.out.println("\n9. FINAL CHECK");

            Product finalProduct =
                    dao.getProductById(productId);

            System.out.println(finalProduct);

            System.out.println("\n===== TEST CRUD HOAN TAT =====");

        } catch (Exception e) {
            System.out.println("TEST CRUD PRODUCT THAT BAI!");
            e.printStackTrace();
        }
    }
}