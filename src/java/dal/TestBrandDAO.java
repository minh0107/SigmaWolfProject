
package dal;

import model.Brand;
import java.util.List;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: test BrandDAO
 */

public class TestBrandDAO {

    public static void main(String[] args) {

        BrandDAO dao = new BrandDAO();

        try {
            System.out.println("===== TEST BRAND DAO =====");

            // 1. Lay danh sach thuong hieu
            List<Brand> brands = dao.getAllBrands();

            System.out.println("\nDANH SACH BRAND:");

            for (Brand brand : brands) {
                System.out.println(brand);
            }

            // 2. Kiem tra tim kiem
            System.out.println("\nTIM KIEM APPLE:");

            List<Brand> results = dao.searchBrands("Apple");

            for (Brand brand : results) {
                System.out.println(brand);
            }

            // 3. Kiem tra trung ten
            System.out.println("\nKIEM TRA TEN APPLE:");

            System.out.println(
                dao.existsBrandName("Apple")
                    ? "Ten da ton tai"
                    : "Ten chua ton tai"
            );

            System.out.println("\n===== TEST HOAN TAT =====");

        } catch (Exception e) {
            System.out.println("TEST BRAND DAO THAT BAI!");
            e.printStackTrace();
        }
    }
}
