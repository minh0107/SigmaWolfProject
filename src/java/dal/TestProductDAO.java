/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Test DAO san pham
 */

import model.Product;
import java.util.List;

public class TestProductDAO {

    public static void main(String[] args) {

        ProductDAO dao = new ProductDAO();

        try {
            System.out.println("===== TEST PRODUCT DAO =====");

            // 1. Lay tat ca san pham
            System.out.println("\nDANH SACH PRODUCT:");

            List<Product> products = dao.getAllProducts();

            if (products.isEmpty()) {
                System.out.println("Chua co san pham nao.");
            }

            for (Product product : products) {
                System.out.println(product);
            }

            // 2. Lay san pham dang hoat dong
            System.out.println("\nPRODUCT DANG HOAT DONG:");

            List<Product> activeProducts =
                    dao.getActiveProducts();

            System.out.println(
                "So san pham: " + activeProducts.size()
            );

            // 3. Tim san pham theo ID
            System.out.println("\nTIM SAN PHAM ID = 1:");

            Product product = dao.getProductById(1);

            if (product != null) {
                System.out.println(product);
            } else {
                System.out.println("Khong tim thay san pham.");
            }

            // 4. Kiem tra bien the trung
            System.out.println("\nKIEM TRA BIEN THE:");

            boolean exists = dao.existsVariant(
                1,
                "iPhone 16",
                "Den",
                "128GB"
            );

            System.out.println(
                exists ? "Bien the da ton tai"
                       : "Bien the chua ton tai"
            );

            // 5. Kiem tra san pham co du lieu lien quan
            System.out.println("\nKIEM TRA REFERENCES:");

            boolean hasReferences = dao.hasReferences(1);

            System.out.println(
                hasReferences
                    ? "San pham co du lieu lien quan"
                    : "San pham chua co du lieu lien quan"
            );

            System.out.println("\n===== TEST HOAN TAT =====");

        } catch (Exception e) {
            System.out.println("TEST PRODUCT DAO THAT BAI!");
            e.printStackTrace();
        }
    }
}