/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.ImageDAO;
import model.Image;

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
 *
 * @author Admin
 */
public class BannerController extends HttpServlet {
   private ImageDAO imageDAO;

    @Override
    public void init() {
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
            out.println("<title>Servlet BannerController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet BannerController at " + request.getContextPath () + "</h1>");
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
            List<Image> banners = imageDAO.getAllBanners();

            request.setAttribute("banners", banners);

            request.getRequestDispatcher(
                "/admin/banner-list.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Khong the tai danh sach banner.", e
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
                createBanner(request, response);

            } else if ("update".equals(action)) {
                updateBanner(request, response);

            } else if ("updateOrder".equals(action)) {
                updateBannerOrder(request, response);

            } else if ("toggleStatus".equals(action)) {
                toggleBannerStatus(request, response);

            } else if ("delete".equals(action)) {
                deleteBanner(request, response);

            } else {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Action khong hop le."
                );
            }

        } catch (NumberFormatException e) {
            redirect(response, request, "invalidNumber");

        } catch (IllegalArgumentException e) {
            redirect(response, request, "invalidData");

        } catch (SQLException e) {

            if (e.getErrorCode() == 2601
                    || e.getErrorCode() == 2627) {

                redirect(response, request, "duplicateOrder");

            } else {
                throw new ServletException(
                    "Loi khi xu ly banner.", e
                );
            }
        }
    }

    // CREATE
    private void createBanner(HttpServletRequest request,
                              HttpServletResponse response)
            throws SQLException, IOException {

        String imageUrl = request.getParameter("imageUrl");

        int displayOrder = Integer.parseInt(
            request.getParameter("displayOrder")
        );

        if (imageUrl == null || imageUrl.trim().isEmpty()
                || displayOrder <= 0) {

            throw new IllegalArgumentException(
                "Duong dan va thu tu banner khong hop le."
            );
        }

        int imageId = imageDAO.insertBanner(
            imageUrl.trim(),
            displayOrder
        );

        redirect(
            response,
            request,
            imageId > 0 ? "created" : "failed"
        );
    }

    // UPDATE
    private void updateBanner(HttpServletRequest request,
                              HttpServletResponse response)
            throws SQLException, IOException {

        int imageId = Integer.parseInt(
            request.getParameter("imageId")
        );

        String imageUrl = request.getParameter("imageUrl");

        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Duong dan banner khong duoc de trong."
            );
        }

        Image banner = imageDAO.getImageById(imageId);

        if (banner == null
                || !"BANNER".equals(banner.getImageType())) {

            redirect(response, request, "notFound");
            return;
        }

        boolean updated = imageDAO.updateImage(
            imageId,
            imageUrl.trim()
        );

        redirect(
            response,
            request,
            updated ? "updated" : "failed"
        );
    }

    // UPDATE DISPLAY ORDER
    private void updateBannerOrder(HttpServletRequest request,
                                   HttpServletResponse response)
            throws SQLException, IOException {

        int imageId = Integer.parseInt(
            request.getParameter("imageId")
        );

        int displayOrder = Integer.parseInt(
            request.getParameter("displayOrder")
        );

        if (displayOrder <= 0) {
            throw new IllegalArgumentException(
                "Thu tu banner phai lon hon 0."
            );
        }

        Image banner = imageDAO.getImageById(imageId);

        if (banner == null
                || !"BANNER".equals(banner.getImageType())) {

            redirect(response, request, "notFound");
            return;
        }

        boolean updated = imageDAO.updateDisplayOrder(
            imageId,
            displayOrder
        );

        redirect(
            response,
            request,
            updated ? "orderUpdated" : "failed"
        );
    }

    // TOGGLE STATUS
    private void toggleBannerStatus(HttpServletRequest request,
                                    HttpServletResponse response)
            throws SQLException, IOException {

        int imageId = Integer.parseInt(
            request.getParameter("imageId")
        );

        Image banner = imageDAO.getImageById(imageId);

        if (banner == null
                || !"BANNER".equals(banner.getImageType())) {

            redirect(response, request, "notFound");
            return;
        }

        boolean newStatus = !banner.isStatus();

        boolean updated = imageDAO.updateStatus(
            imageId,
            newStatus
        );

        redirect(
            response,
            request,
            updated
                ? (newStatus ? "activated" : "deactivated")
                : "failed"
        );
    }

    // DELETE
    private void deleteBanner(HttpServletRequest request,
                              HttpServletResponse response)
            throws SQLException, IOException {

        int imageId = Integer.parseInt(
            request.getParameter("imageId")
        );

        Image banner = imageDAO.getImageById(imageId);

        if (banner == null
                || !"BANNER".equals(banner.getImageType())) {

            redirect(response, request, "notFound");
            return;
        }

        boolean deleted = imageDAO.deleteImage(imageId);

        redirect(
            response,
            request,
            deleted ? "deleted" : "failed"
        );
    }

    private void redirect(HttpServletResponse response,
                          HttpServletRequest request,
                          String message) throws IOException {

        response.sendRedirect(
            request.getContextPath()
            + "/admin/banners?message=" + message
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
