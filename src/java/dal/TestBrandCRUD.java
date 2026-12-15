/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

import java.util.List;
import model.Brand;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Test crud cac hang dien thoai
 */
public class TestBrandCRUD {

    public static void main(String[] args) {

        BrandDAO dao = new BrandDAO();

        try {
            System.out.println("===== TEST CRUD BRAND =====");

            // 1. CREATE - Them thuong hieu
            System.out.println("\n1. CREATE BRAND");

            String testName = "Sony Test";

            if (dao.existsBrandName(testName)) {
                System.out.println("Brand test da ton tai, bo qua CREATE.");
            } else {
                Brand newBrand = new Brand(
                    0,
                    testName,
                    "assets/brands/sony.png",
                    "Thuong hieu dung de kiem thu CRUD.",
                    true
                );

                boolean inserted = dao.insertBrand(newBrand);

                System.out.println(
                    inserted ? "Them thanh cong!" : "Them that bai!"
                );
            }

            // Tim lai brand vua them
            List<Brand> brands = dao.searchBrands(testName);

            Brand testBrand = null;

            for (Brand brand : brands) {
                if (brand.getBrandName().equals(testName)) {
                    testBrand = brand;
                    break;
                }
            }

            if (testBrand == null) {
                System.out.println("Khong tim thay brand test.");
                return;
            }

            int brandId = testBrand.getBrandId();

            System.out.println("Brand ID: " + brandId);

            // 2. UPDATE - Sua thuong hieu
            System.out.println("\n2. UPDATE BRAND");

            testBrand.setBrandName("Sony Mobile Test");
            testBrand.setDescription("Da cap nhat thong tin.");

            boolean updated = dao.updateBrand(testBrand);

            System.out.println(
                updated ? "Cap nhat thanh cong!" : "Cap nhat that bai!"
            );

            // 3. DEACTIVATE - An thuong hieu
            System.out.println("\n3. DEACTIVATE BRAND");

            boolean deactivated = dao.updateStatus(brandId, false);

            System.out.println(
                deactivated ? "An thuong hieu thanh cong!"
                            : "An thuong hieu that bai!"
            );

            // 4. VERIFY - Kiem tra trang thai
            System.out.println("\n4. VERIFY BRAND");

            Brand result = dao.getBrandById(brandId);

            if (result != null) {
                System.out.println(result);

                System.out.println(
                    result.isStatus()
                        ? "Brand dang hoat dong."
                        : "Brand da duoc an thanh cong."
                );
            }

            // 5. ACTIVATE - Hien lai thuong hieu
            System.out.println("\n5. ACTIVATE BRAND");

            boolean activated = dao.updateStatus(brandId, true);

            System.out.println(
                activated ? "Hien thuong hieu thanh cong!"
                          : "Hien thuong hieu that bai!"
            );

            System.out.println("\n===== TEST CRUD HOAN TAT =====");

        } catch (Exception e) {
            System.out.println("TEST CRUD THAT BAI!");
            e.printStackTrace();
        }
    }
}
