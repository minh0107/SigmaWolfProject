/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.ImageDAO;
import dal.ProductDAO;
import model.Image;
import model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: quan ly hinh anh san pham
 */
public class ProductImageController extends HttpServlet {
   private ImageDAO imageDAO;
    private ProductDAO productDAO;

    @Override
    public void init() {
        imageDAO = new ImageDAO();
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
            out.println("<title>Servlet ProductImageController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ProductImageController at " + request.getContextPath () + "</h1>");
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
    try {
            int productId = Integer.parseInt(
                request.getParameter("id")
            );

            Product product = productDAO.getProductById(productId);

            if (product == null) {
                response.sendRedirect(
                    request.getContextPath()
                    + "/admin/products?message=notFound"
                );
                return;
            }

            List<Image> images =
                    imageDAO.getProductImagesForAdmin(productId);

            request.setAttribute("product", product);
            request.setAttribute("images", images);

            request.getRequestDispatcher(
                "/admin/product-images.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(
                request.getContextPath()
                + "/admin/products?message=invalidId"
            );

        } catch (SQLException e) {
            throw new ServletException(
                "Khong the tai album anh san pham.", e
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
    String action = request.getParameter("action");

        try {
            if ("create".equals(action)) {
                createImage(request, response);

            } else if ("update".equals(action)) {
                updateImage(request, response);

            } else if ("updateOrder".equals(action)) {
                updateOrder(request, response);

            } else if ("toggleStatus".equals(action)) {
                toggleStatus(request, response);

            } else if ("delete".equals(action)) {
                deleteImage(request, response);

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

                redirect(request, response, "duplicateOrder");

            } else {
                throw new ServletException(
                    "Loi khi xu ly album anh.", e
                );
            }
        }
    }

    // Them anh
    private void createImage(HttpServletRequest request,
                             HttpServletResponse response)
            throws SQLException, IOException {

        int productId = Integer.parseInt(
            request.getParameter("productId")
        );

        String imageUrl = request.getParameter("imageUrl");

        int displayOrder = Integer.parseInt(
            request.getParameter("displayOrder")
        );

        if (imageUrl == null || imageUrl.trim().isEmpty()
                || displayOrder <= 0) {

            throw new IllegalArgumentException(
                "Duong dan anh va thu tu khong hop le."
            );
        }

        int imageId = imageDAO.insertProductImage(
            productId,
            imageUrl.trim(),
            displayOrder
        );

        redirect(
            request,
            response,
            imageId > 0 ? "created" : "failed",
            productId
        );
    }

    // Sua duong dan anh
    private void updateImage(HttpServletRequest request,
                             HttpServletResponse response)
            throws SQLException, IOException {

        int imageId = Integer.parseInt(
            request.getParameter("imageId")
        );

        int productId = Integer.parseInt(
            request.getParameter("productId")
        );

        String imageUrl = request.getParameter("imageUrl");

        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Duong dan anh khong duoc de trong."
            );
        }

        Image image = imageDAO.getImageById(imageId);

        if (image == null
                || !"PRODUCT".equals(image.getImageType())
                || !Integer.valueOf(productId).equals(image.getProductId())) {

            redirect(request, response, "notFound", productId);
            return;
        }

        boolean updated = imageDAO.updateImage(
            imageId,
            imageUrl.trim()
        );

        redirect(
            request,
            response,
            updated ? "updated" : "failed",
            productId
        );
    }

    // Cap nhat thu tu anh
    private void updateOrder(HttpServletRequest request,
                             HttpServletResponse response)
            throws SQLException, IOException {

        int imageId = Integer.parseInt(
            request.getParameter("imageId")
        );

        int productId = Integer.parseInt(
            request.getParameter("productId")
        );

        int displayOrder = Integer.parseInt(
            request.getParameter("displayOrder")
        );

        if (displayOrder <= 0) {
            throw new IllegalArgumentException(
                "Thu tu phai lon hon 0."
            );
        }

        boolean updated = imageDAO.updateDisplayOrder(
            imageId,
            displayOrder
        );

        redirect(
            request,
            response,
            updated ? "orderUpdated" : "failed",
            productId
        );
    }

    // An / hien anh
    private void toggleStatus(HttpServletRequest request,
                              HttpServletResponse response)
            throws SQLException, IOException {

        int imageId = Integer.parseInt(
            request.getParameter("imageId")
        );

        int productId = Integer.parseInt(
            request.getParameter("productId")
        );

        Image image = imageDAO.getImageById(imageId);

        if (image == null
                || !"PRODUCT".equals(image.getImageType())
                || !Integer.valueOf(productId).equals(image.getProductId())) {

            redirect(request, response, "notFound", productId);
            return;
        }

        boolean newStatus = !image.isStatus();

        boolean updated = imageDAO.updateStatus(
            imageId,
            newStatus
        );

        redirect(
            request,
            response,
            updated
                ? (newStatus ? "activated" : "deactivated")
                : "failed",
            productId
        );
    }

    // Xoa anh
    private void deleteImage(HttpServletRequest request,
                             HttpServletResponse response)
            throws SQLException, IOException {

        int imageId = Integer.parseInt(
            request.getParameter("imageId")
        );

        int productId = Integer.parseInt(
            request.getParameter("productId")
        );

        Image image = imageDAO.getImageById(imageId);

        if (image == null
                || !"PRODUCT".equals(image.getImageType())
                || !Integer.valueOf(productId).equals(image.getProductId())) {

            redirect(request, response, "notFound", productId);
            return;
        }

        boolean deleted = imageDAO.deleteImage(imageId);

        redirect(
            request,
            response,
            deleted ? "deleted" : "failed",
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
            + "/admin/product-images?id="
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
