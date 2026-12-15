/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.ImageDAO;
import dal.ProductDAO;
import model.Image;
import dal.BrandDAO;
import model.Brand;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.sql.SQLException;
import java.util.List;
import model.Product;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Trang chu
 */

public class HomeController extends HttpServlet {
   private ImageDAO imageDAO;
   private BrandDAO brandDAO;
   private ProductDAO productDAO;

    @Override
    public void init() {

        imageDAO = new ImageDAO();
        productDAO = new ProductDAO();
        brandDAO = new BrandDAO();
    }
    
    /** 
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet HomeController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet HomeController at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    } 

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /** 
     * Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
    //    request.getRequestDispatcher("/index.jsp").forward(request, response);
     try {

        // 1. Lay banner dang hoat dong
        List<Image> banners =
                imageDAO.getActiveBanners();

        // 2. Lay san pham noi bat
        List<Product> featuredProducts =
                productDAO.getFeaturedProducts(6);

        // 3. Lay san pham moi nhat
        List<Product> newestProducts =
                productDAO.getNewestProducts(6);

        // 4. Lay danh sach thuong hieu
        List<Brand> brands =
                brandDAO.getAllBrands();

        // Chi hien thi thuong hieu dang hoat dong
        brands.removeIf(brand -> !brand.isStatus());

        // 5. Truyen du lieu sang index.jsp
        request.setAttribute("banners", banners);

        request.setAttribute(
            "featuredProducts",
            featuredProducts
        );

        request.setAttribute(
            "newestProducts",
            newestProducts
        );

        request.setAttribute(
            "brands",
            brands
        );

        // 6. Hien thi trang chu
        request.getRequestDispatcher(
            "/index.jsp"
        ).forward(request, response);

    } catch (SQLException e) {

        throw new ServletException(
            "Khong the tai du lieu trang chu SigmaWolf.",
            e
        );
    }
    } 
 
    /** 
     * Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
    //    processRequest(request, response);
    doGet(request, response);
    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "SigmaWolf Home Controller";
    }// </editor-fold>

}
