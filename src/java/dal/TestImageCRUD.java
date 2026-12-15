/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Test CRUD image
 */

public class TestImageCRUD {

    public static void main(String[] args) {

        ImageDAO dao = new ImageDAO();

        int productImageId = -1;
        int bannerId = -1;

        try {
            System.out.println("===== TEST IMAGE CRUD =====");

            // 1. CREATE PRODUCT IMAGE
            System.out.println("\n1. CREATE PRODUCT IMAGE");

            productImageId = dao.insertProductImage(
                10,
                "assets/products/test/test-front.png",
                999
            );

            System.out.println(
                productImageId > 0
                    ? "Them anh san pham thanh cong! ID: " + productImageId
                    : "Them anh san pham that bai!"
            );

            // 2. UPDATE PRODUCT IMAGE
            System.out.println("\n2. UPDATE PRODUCT IMAGE");

            boolean imageUpdated = dao.updateImage(
                productImageId,
                "assets/products/test/test-back.png"
            );

            System.out.println(
                imageUpdated
                    ? "Cap nhat duong dan anh thanh cong!"
                    : "Cap nhat anh that bai!"
            );

            // 3. UPDATE DISPLAY ORDER
            System.out.println("\n3. UPDATE DISPLAY ORDER");

            boolean orderUpdated =
                    dao.updateDisplayOrder(productImageId, 998);

            System.out.println(
                orderUpdated
                    ? "Cap nhat thu tu anh thanh cong!"
                    : "Cap nhat thu tu anh that bai!"
            );

            // 4. HIDE IMAGE
            System.out.println("\n4. HIDE PRODUCT IMAGE");

            boolean hidden =
                    dao.updateStatus(productImageId, false);

            System.out.println(
                hidden ? "An anh thanh cong!"
                       : "An anh that bai!"
            );

            // 5. SHOW IMAGE
            System.out.println("\n5. SHOW PRODUCT IMAGE");

            boolean shown =
                    dao.updateStatus(productImageId, true);

            System.out.println(
                shown ? "Hien anh thanh cong!"
                      : "Hien anh that bai!"
            );

            // 6. CREATE BANNER
            System.out.println("\n6. CREATE BANNER");

            bannerId = dao.insertBanner(
                "assets/banners/test-banner.webp",
                999
            );

            System.out.println(
                bannerId > 0
                    ? "Them banner thanh cong! ID: " + bannerId
                    : "Them banner that bai!"
            );

            // 7. CHECK ACTIVE BANNERS
            System.out.println("\n7. CHECK ACTIVE BANNERS");

            System.out.println(
                "So banner dang hoat dong: "
                + dao.getActiveBanners().size()
            );

            // 8. UPDATE BANNER
            System.out.println("\n8. UPDATE BANNER");

            boolean bannerUpdated = dao.updateImage(
                bannerId,
                "assets/banners/test-banner-updated.webp"
            );

            System.out.println(
                bannerUpdated
                    ? "Cap nhat banner thanh cong!"
                    : "Cap nhat banner that bai!"
            );

            // 9. DELETE TEST DATA
            System.out.println("\n9. DELETE TEST DATA");

            boolean imageDeleted =
                    dao.deleteImage(productImageId);

            boolean bannerDeleted =
                    dao.deleteImage(bannerId);

            System.out.println(
                imageDeleted
                    ? "Xoa anh san pham thanh cong!"
                    : "Xoa anh san pham that bai!"
            );

            System.out.println(
                bannerDeleted
                    ? "Xoa banner thanh cong!"
                    : "Xoa banner that bai!"
            );

            System.out.println("\n===== TEST CRUD HOAN TAT =====");

        } catch (Exception e) {

            System.out.println("TEST IMAGE CRUD THAT BAI!");
            e.printStackTrace();

        } finally {

            // Don dep du lieu neu qua trinh test bi loi
            try {
                if (productImageId > 0) {
                    dao.deleteImage(productImageId);
                }

                if (bannerId > 0) {
                    dao.deleteImage(bannerId);
                }

            } catch (Exception e) {
                System.out.println(
                    "Can kiem tra lai du lieu test trong IMAGE."
                );
            }
        }
    }
}
