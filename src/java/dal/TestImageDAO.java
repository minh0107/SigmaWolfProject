/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Test dao image
 */

import model.Image;
import java.util.List;

public class TestImageDAO {

    public static void main(String[] args) {

        ImageDAO dao = new ImageDAO();

        try {
            System.out.println("===== TEST IMAGE DAO =====");

            // 1. Lay album anh san pham ID = 1
            System.out.println("\nPRODUCT IMAGES:");

            List<Image> productImages =
                    dao.getProductImages(1);

            if (productImages.isEmpty()) {
                System.out.println("San pham chua co album anh.");
            }

            for (Image image : productImages) {
                System.out.println(image);
            }

            // 2. Lay banner dang hoat dong
            System.out.println("\nACTIVE BANNERS:");

            List<Image> activeBanners =
                    dao.getActiveBanners();

            if (activeBanners.isEmpty()) {
                System.out.println("Chua co banner hoat dong.");
            }

            for (Image image : activeBanners) {
                System.out.println(image);
            }

            // 3. Lay tat ca banner
            System.out.println("\nALL BANNERS:");

            List<Image> allBanners =
                    dao.getAllBanners();

            System.out.println(
                "Tong so banner: " + allBanners.size()
            );

            // 4. Kiem tra anh theo ID
            System.out.println("\nGET IMAGE BY ID:");

            Image image = dao.getImageById(1);

            if (image != null) {
                System.out.println(image);
            } else {
                System.out.println("Chua co anh ID = 1.");
            }

            System.out.println("\n===== TEST HOAN TAT =====");

        } catch (Exception e) {
            System.out.println("TEST IMAGE DAO THAT BAI!");
            e.printStackTrace();
        }
    }
}