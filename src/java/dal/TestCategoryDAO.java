
package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: test BrandDAO
 */

import model.Category;
import java.util.List;

public class TestCategoryDAO {

    public static void main(String[] args) {

        CategoryDAO dao = new CategoryDAO();

        try {
            System.out.println("===== TEST CATEGORY DAO =====");

            // 1. Lay tat ca category
            System.out.println("\nDANH SACH CATEGORY:");

            List<Category> categories =
                    dao.getAllCategories();

            for (Category category : categories) {
                System.out.println(category);
            }

            // 2. Tim kiem Gaming
            System.out.println("\nTIM KIEM GAMING:");

            List<Category> results =
                    dao.searchCategories("Gaming");

            for (Category category : results) {
                System.out.println(category);
            }

            // 3. Kiem tra trung ten
            System.out.println("\nKIEM TRA TEN GAMING:");

            System.out.println(
                dao.existsCategoryName("Gaming")
                    ? "Ten da ton tai"
                    : "Ten chua ton tai"
            );

            // 4. Lay category dang hoat dong
            System.out.println("\nCATEGORY DANG HOAT DONG:");

            List<Category> activeCategories =
                    dao.getActiveCategories();

            for (Category category : activeCategories) {
                System.out.println(category.getCategoryName());
            }

            System.out.println("\n===== TEST HOAN TAT =====");

        } catch (Exception e) {
            System.out.println("TEST CATEGORY DAO THAT BAI!");
            e.printStackTrace();
        }
    }
}
