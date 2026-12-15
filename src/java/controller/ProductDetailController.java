/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.ProductDAO;
import dal.ImageDAO;

import model.Product;
import model.Image;
import model.SpecificationGroup;
import utils.SpecificationParser;
        
import jakarta.servlet.ServletException;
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
 * Description: Lay thong tin, mau sac, dung luong va album anh cho chi tiet san pham
 */

public class ProductDetailController extends HttpServlet {
   private ProductDAO productDAO;
    private ImageDAO imageDAO;
    
    public ProductDetailController() {
        super();
    }

    @Override
    public void init() {
        productDAO = new ProductDAO();
        imageDAO = new ImageDAO();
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
            out.println("<title>Servlet ProductDetailController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ProductDetailController at " + request.getContextPath () + "</h1>");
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

        // 1. Lay Product ID
        String idParam = request.getParameter("id");

        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect(
                request.getContextPath() + "/products"
            );
            return;
        }

        int productId = Integer.parseInt(idParam);

        // 2. Lay san pham duoc chon
        Product product = productDAO.getProductDetailById(productId);

        if (product == null || !product.isStatus()) {
            response.sendError(
                HttpServletResponse.SC_NOT_FOUND,
                "Khong tim thay san pham."
            );
            return;
        }

        // 3. Lay mau hien tai duoc yeu cau
        String requestedColor = request.getParameter("color");

        // 4. Neu khach hang chuyen dung luong,
        // tim mau cu trong dung luong moi
        if (requestedColor != null
                && !requestedColor.trim().isEmpty()) {

            List<Product> requestedVariants =
                    productDAO.getVariants(
                        product.getBrandId(),
                        product.getProductName(),
                        product.getStorage()
                    );

            Product matchedColor = null;

            for (Product variant : requestedVariants) {

                if (variant.getColor() != null
                        && variant.getColor().equalsIgnoreCase(
                            requestedColor.trim()
                        )) {

                    matchedColor = variant;
                    break;
                }
            }

            // Neu co mau trung khop, giu mau do
            if (matchedColor != null) {
               product = productDAO.getProductDetailById(matchedColor.getProductId()
                );
            }

            // Neu khong co mau trung khop,
            // giu san pham dai dien ban dau
        }

        // 5. Lay lai danh sach mau theo bien the dang chon
        List<Product> colorVariants =
                productDAO.getVariants(
                    product.getBrandId(),
                    product.getProductName(),
                    product.getStorage()
                );

        // 6. Lay danh sach dung luong
        List<Product> storageVariants =
                productDAO.getStorageVariants(
                    product.getBrandId(),
                    product.getProductName()
                );

        // 7. Lay album anh cua bien the dang chon
        List<Image> images =
                imageDAO.getProductImages(product.getProductId());

        // 8. Truyen du lieu sang JSP
        // Phan tich mo ta thanh cac nhom thong so
        List<SpecificationGroup> specifications =
                SpecificationParser.parse(product.getDescription());

        // Truyen du lieu sang JSP
        request.setAttribute("product", product);

        request.setAttribute(
            "specifications",
            specifications
        );

        request.setAttribute(
            "colorVariants", colorVariants
        );

        request.setAttribute(
            "storageVariants", storageVariants
        );

        request.setAttribute("images", images);

        // 9. Hien thi trang chi tiet
        request.getRequestDispatcher(
            "/products/product-detail.jsp"
        ).forward(request, response);

    } catch (NumberFormatException e) {

        response.sendRedirect(
            request.getContextPath()
            + "/products?message=invalidId"
        );

    } catch (SQLException e) {

        throw new ServletException(
            "Khong the tai chi tiet san pham.", e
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
        processRequest(request, response);
    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "SigmaWolf Product Detail Controller";
    }// </editor-fold>

}
