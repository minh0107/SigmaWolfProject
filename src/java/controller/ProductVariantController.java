/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.ProductDAO;
import model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: quan ly cac bien the cua san pham
 */

public class ProductVariantController extends HttpServlet {
   private ProductDAO productDAO;

    @Override
    public void init() {
        productDAO = new ProductDAO();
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
            out.println("<title>Servlet ProductVariantController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ProductVariantController at " + request.getContextPath () + "</h1>");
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
            int id = Integer.parseInt(request.getParameter("id"));

            Product baseProduct = productDAO.getProductById(id);

            if (baseProduct == null) {
                response.sendRedirect(
                    request.getContextPath()
                    + "/admin/products?message=notFound"
                );
                return;
            }

            List<Product> variants =
                productDAO.getVariantsForAdmin(
                    baseProduct.getBrandId(),
                    baseProduct.getProductName(),
                    baseProduct.getStorage()
                );

            request.setAttribute("baseProduct", baseProduct);
            request.setAttribute("variants", variants);

            request.getRequestDispatcher(
                "/admin/product-variants.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(
                request.getContextPath()
                + "/admin/products?message=invalidId"
            );

        } catch (SQLException e) {
            throw new ServletException(
                "Khong the tai danh sach bien the.", e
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
    request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            if ("create".equals(action)) {
                createVariant(request, response);

            } else if ("update".equals(action)) {
                updateVariant(request, response);

            } else if ("updateStock".equals(action)) {
                updateVariantStock(request, response);

            } else if ("toggleStatus".equals(action)) {
                toggleVariantStatus(request, response);

            } else {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Action khong hop le."
                );
            }

        } catch (NumberFormatException e) {
            redirect(request, response, "invalidNumber");

        } catch (IllegalArgumentException e) {
            redirect(request, response, "invalidData");

        } catch (SQLException e) {

            if (e.getErrorCode() == 2601
                    || e.getErrorCode() == 2627) {

                redirect(request, response, "duplicate");

            } else {
                throw new ServletException(
                    "Loi khi xu ly bien the.", e
                );
            }
        }
    }

    // CREATE: Them mau moi cho cung san pham va dung luong
    private void createVariant(HttpServletRequest request,
                               HttpServletResponse response)
            throws SQLException, IOException {

        int baseId = Integer.parseInt(
            request.getParameter("baseProductId")
        );

        Product base = productDAO.getProductById(baseId);

        if (base == null) {
            redirect(request, response, "notFound");
            return;
        }

        String color = request.getParameter("color");

        if (color == null || color.trim().isEmpty()) {
            redirect(request, response, "invalidData");
            return;
        }

        color = color.trim();

        if (productDAO.existsVariant(
                base.getBrandId(),
                base.getProductName(),
                color,
                base.getStorage())) {

            redirect(request, response, "duplicate");
            return;
        }

        Product variant = new Product();

        variant.setBrandId(base.getBrandId());
        variant.setCategoryId(base.getCategoryId());
        variant.setProductName(base.getProductName());
        variant.setDescription(base.getDescription());

        variant.setColor(color);
        variant.setStorage(base.getStorage());

        variant.setPrice(base.getPrice());
        variant.setOriginalPrice(base.getOriginalPrice());

        int stock = Integer.parseInt(
            request.getParameter("stockQuantity")
        );

        if (stock < 0) {
            throw new IllegalArgumentException(
                "Ton kho khong duoc am."
            );
        }

        variant.setStockQuantity(stock);
        variant.setImageUrl(request.getParameter("imageUrl"));
        variant.setStatus(true);
        variant.setFeatured(base.isFeatured());

        int newId = productDAO.insertProduct(variant);

        redirect(
            request,
            response,
            newId > 0 ? "created" : "failed",
            baseId
        );
    }

    // UPDATE: Sua mau sac va gia cua bien the
    private void updateVariant(HttpServletRequest request,
                               HttpServletResponse response)
            throws SQLException, IOException {

        int productId = Integer.parseInt(
            request.getParameter("productId")
        );

        Product product = productDAO.getProductById(productId);

        if (product == null) {
            redirect(request, response, "notFound");
            return;
        }

        String color = request.getParameter("color");

        if (color == null || color.trim().isEmpty()) {
            redirect(request, response, "invalidData");
            return;
        }

        color = color.trim();

        if (productDAO.existsVariant(
                product.getBrandId(),
                product.getProductName(),
                color,
                product.getStorage(),
                productId)) {

            redirect(
                request,
                response,
                "duplicate",
                productId
            );
            return;
        }

        BigDecimal price = new BigDecimal(
            request.getParameter("price")
        );

        String originalParam = request.getParameter("originalPrice");

        BigDecimal originalPrice = null;

        if (originalParam != null && !originalParam.trim().isEmpty()) {
            originalPrice = new BigDecimal(originalParam.trim());
        }

        if (price.compareTo(BigDecimal.ZERO) < 0
                || (originalPrice != null
                && originalPrice.compareTo(price) < 0)) {

            throw new IllegalArgumentException(
                "Gia san pham khong hop le."
            );
        }

        product.setColor(color);
        product.setPrice(price);
        product.setOriginalPrice(originalPrice);

        String imageUrl = request.getParameter("imageUrl");

        if (imageUrl != null) {
            product.setImageUrl(imageUrl.trim());
        }

        boolean updated = productDAO.updateProduct(product);

        redirect(
            request,
            response,
            updated ? "updated" : "failed",
            productId
        );
    }

    // UPDATE STOCK
    private void updateVariantStock(HttpServletRequest request,
                                    HttpServletResponse response)
            throws SQLException, IOException {

        int productId = Integer.parseInt(
            request.getParameter("productId")
        );

        int quantity = Integer.parseInt(
            request.getParameter("stockQuantity")
        );

        if (quantity < 0) {
            throw new IllegalArgumentException(
                "Ton kho khong duoc am."
            );
        }

        boolean updated =
                productDAO.updateStock(productId, quantity);

        redirect(
            request,
            response,
            updated ? "stockUpdated" : "failed",
            productId
        );
    }

    // AN / HIEN BIEN THE
    private void toggleVariantStatus(HttpServletRequest request,
                                     HttpServletResponse response)
            throws SQLException, IOException {

        int productId = Integer.parseInt(
            request.getParameter("productId")
        );

        Product product = productDAO.getProductById(productId);

        if (product == null) {
            redirect(request, response, "notFound");
            return;
        }

        boolean newStatus = !product.isStatus();

        boolean updated =
                productDAO.updateStatus(productId, newStatus);

        redirect(
            request,
            response,
            updated
                ? (newStatus ? "activated" : "deactivated")
                : "failed",
            productId
        );
    }

    private void redirect(HttpServletRequest request,
                          HttpServletResponse response,
                          String message)
            throws IOException {

        response.sendRedirect(
            request.getContextPath()
            + "/admin/products?message=" + message
        );
    }

    private void redirect(HttpServletRequest request,
                          HttpServletResponse response,
                          String message,
                          int productId)
            throws IOException {

        response.sendRedirect(
            request.getContextPath()
            + "/admin/product-variants?id="
            + productId
            + "&message=" + message
        );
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
