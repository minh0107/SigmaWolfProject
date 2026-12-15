/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.BrandDAO;
import model.Brand;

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
 * Description: Servlet Brand
 */
public class BrandController extends HttpServlet {
    private BrandDAO brandDAO;
        @Override
    public void init() {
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
            out.println("<title>Servlet BrandController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet BrandController at " + request.getContextPath () + "</h1>");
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

        String keyword = request.getParameter("keyword");

        try {
            List<Brand> brands;

            if (keyword != null && !keyword.trim().isEmpty()) {
                brands = brandDAO.searchBrands(keyword.trim());
            } else {
                brands = brandDAO.getAllBrands();
            }

            request.setAttribute("brands", brands);
            request.setAttribute("keyword", keyword);

            request.getRequestDispatcher(
                "/admin/brand-list.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Khong the tai danh sach thuong hieu.", e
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
                createBrand(request, response);

            } else if ("update".equals(action)) {
                updateBrand(request, response);

            } else if ("toggleStatus".equals(action)) {
                toggleBrandStatus(request, response);

            } else {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Action khong hop le."
                );
            }

        } catch (SQLException e) {
            throw new ServletException(
                "Khong the xu ly thuong hieu.", e
            );
        }
    }

    // Them thuong hieu
    private void createBrand(HttpServletRequest request,
                             HttpServletResponse response)
            throws SQLException, IOException {

        String name = request.getParameter("brandName");
        String logo = request.getParameter("logo");
        String description = request.getParameter("description");

        if (name == null || name.trim().isEmpty()) {
            redirect(response, request, "invalidName");
            return;
        }

        if (brandDAO.existsBrandName(name.trim())) {
            redirect(response, request, "duplicate");
            return;
        }

        Brand brand = new Brand(
            0,
            name.trim(),
            logo,
            description,
            true
        );

        if (brandDAO.insertBrand(brand)) {
            redirect(response, request, "created");
        } else {
            redirect(response, request, "failed");
        }
    }

    // Cap nhat thuong hieu
    private void updateBrand(HttpServletRequest request,
                             HttpServletResponse response)
            throws SQLException, IOException {

        int id = Integer.parseInt(request.getParameter("brandId"));

        String name = request.getParameter("brandName");
        String logo = request.getParameter("logo");
        String description = request.getParameter("description");

        if (name == null || name.trim().isEmpty()) {
            redirect(response, request, "invalidName");
            return;
        }

        if (brandDAO.existsBrandName(name.trim(), id)) {
            redirect(response, request, "duplicate");
            return;
        }

        Brand oldBrand = brandDAO.getBrandById(id);

        if (oldBrand == null) {
            redirect(response, request, "notFound");
            return;
        }

        Brand brand = new Brand(
            id,
            name.trim(),
            logo,
            description,
            oldBrand.isStatus()
        );

        if (brandDAO.updateBrand(brand)) {
            redirect(response, request, "updated");
        } else {
            redirect(response, request, "failed");
        }
    }

    // An hoac hien thuong hieu
    private void toggleBrandStatus(HttpServletRequest request,
                                   HttpServletResponse response)
            throws SQLException, IOException {

        int id = Integer.parseInt(request.getParameter("brandId"));

        Brand brand = brandDAO.getBrandById(id);

        if (brand == null) {
            redirect(response, request, "notFound");
            return;
        }

        boolean newStatus = !brand.isStatus();

        if (brandDAO.updateStatus(id, newStatus)) {
            redirect(response, request,
                newStatus ? "activated" : "deactivated");
        } else {
            redirect(response, request, "failed");
        }
    }

    // Chuyen huong sau khi xu ly
    private void redirect(HttpServletResponse response,
                          HttpServletRequest request,
                          String message) throws IOException {

        response.sendRedirect(
            request.getContextPath()
            + "/admin/brands?message=" + message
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
