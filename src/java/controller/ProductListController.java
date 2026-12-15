/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.BrandDAO;
import dal.CategoryDAO;
import dal.ProductDAO;
import model.Brand;
import model.Category;
import model.Product;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;



/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Danh sach san pham
 */

public class ProductListController extends HttpServlet {
    private ProductDAO productDAO;
    private BrandDAO brandDAO;
    private CategoryDAO categoryDAO;

    private static final int PAGE_SIZE = 9;

    @Override
    public void init() {
        productDAO = new ProductDAO();
        brandDAO = new BrandDAO();
        categoryDAO = new CategoryDAO();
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
            out.println("<title>Servlet ProductListController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ProductListController at " + request.getContextPath () + "</h1>");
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
    //    processRequest(request, response);
    request.setCharacterEncoding("UTF-8");

    try {

        // 1. Lay tham so tim kiem
        String keyword = request.getParameter("keyword");

        String brandParam = request.getParameter("brandId");
        String categoryParam = request.getParameter("categoryId");

        String minParam = request.getParameter("minPrice");
        String maxParam = request.getParameter("maxPrice");

        String sort = request.getParameter("sort");

        // 2. Chuyen doi tham so
        Integer brandId = parseInteger(brandParam);
        Integer categoryId = parseInteger(categoryParam);

        BigDecimal minPrice = parsePrice(minParam);
        BigDecimal maxPrice = parsePrice(maxParam);

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new IllegalArgumentException(
                "Gia toi thieu khong duoc lon hon gia toi da."
            );
        }

        // 3. Lay so trang
        int page = 1;

        String pageParam = request.getParameter("page");

        if (pageParam != null && !pageParam.isEmpty()) {
            page = Integer.parseInt(pageParam);
        }

        if (page < 1) {
            page = 1;
        }

        // 4. Dem tong so san pham
        int totalProducts =
                productDAO.countCustomerProducts(
                    keyword,
                    brandId,
                    categoryId,
                    minPrice,
                    maxPrice
                );

        int totalPages = (int) Math.ceil(
            (double) totalProducts / PAGE_SIZE
        );

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        // 5. Lay danh sach san pham
        List<Product> products =
                productDAO.getCustomerProducts(
                    keyword,
                    brandId,
                    categoryId,
                    minPrice,
                    maxPrice,
                    sort,
                    page,
                    PAGE_SIZE
                );

        // 6. Lay hang va loai may
        List<Brand> brands = brandDAO.getAllBrands();

        List<Category> categories =
                categoryDAO.getAllCategories();

        brands.removeIf(brand -> !brand.isStatus());

        categories.removeIf(category -> !category.isStatus());

        // 7. Truyen du lieu sang JSP
        request.setAttribute("products", products);

        request.setAttribute("brands", brands);
        request.setAttribute("categories", categories);

        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedBrand", brandId);
        request.setAttribute("selectedCategory", categoryId);

        request.setAttribute("minPrice", minParam);
        request.setAttribute("maxPrice", maxParam);

        request.setAttribute(
            "selectedSort",
            sort == null ? "newest" : sort
        );

        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalProducts", totalProducts);

        // 8. Forward sang JSP
        request.getRequestDispatcher(
            "/products/product-list.jsp"
        ).forward(request, response);

    } catch (IllegalArgumentException e) {

        // Loi tham so tim kiem, loc hoac phan trang
        response.sendRedirect(
            request.getContextPath()
            + "/products?message=invalidFilter"
        );

    } catch (SQLException e) {

        // Loi truy van database
        throw new ServletException(
            "Khong the tai danh sach dien thoai.", e
        );
    }
    }

    private Integer parseInteger(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        int number = Integer.parseInt(value);

        if (number <= 0) {
            throw new IllegalArgumentException(
                "ID loc khong hop le."
            );
        }

        return number;
    }

    private BigDecimal parsePrice(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        BigDecimal price = new BigDecimal(value.trim());

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "Gia khong duoc am."
            );
        }

        return price;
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
    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
