/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.CategoryDAO;
import model.Category;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: Servlet Category
 */

public class CategoryController extends HttpServlet {
   private CategoryDAO categoryDAO;

    @Override
    public void init() {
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
            out.println("<title>Servlet CategoryController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet CategoryController at " + request.getContextPath () + "</h1>");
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
            List<Category> categories;

            if (keyword != null && !keyword.trim().isEmpty()) {
                categories = categoryDAO.searchCategories(keyword.trim());
            } else {
                categories = categoryDAO.getAllCategories();
            }

            request.setAttribute("categories", categories);
            request.setAttribute("keyword", keyword);

            request.getRequestDispatcher(
                "/admin/category-list.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Khong the tai danh sach loai may.", e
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
                createCategory(request, response);

            } else if ("update".equals(action)) {
                updateCategory(request, response);

            } else if ("toggleStatus".equals(action)) {
                toggleCategoryStatus(request, response);

            } else {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Action khong hop le."
                );
            }

        } catch (SQLException e) {
            throw new ServletException(
                "Khong the xu ly loai may.", e
            );
        } catch (NumberFormatException e) {
            response.sendRedirect(
                request.getContextPath()
                + "/admin/categories?message=invalidId"
            );
        }
    }

    // CREATE
    private void createCategory(HttpServletRequest request,
                                HttpServletResponse response)
            throws SQLException, IOException {

        String name = request.getParameter("categoryName");
        String description = request.getParameter("description");

        if (name == null || name.trim().isEmpty()) {
            redirect(response, request, "invalidName");
            return;
        }

        if (categoryDAO.existsCategoryName(name.trim())) {
            redirect(response, request, "duplicate");
            return;
        }

        Category category = new Category(
            0,
            name.trim(),
            description,
            true
        );

        if (categoryDAO.insertCategory(category)) {
            redirect(response, request, "created");
        } else {
            redirect(response, request, "failed");
        }
    }

    // UPDATE
    private void updateCategory(HttpServletRequest request,
                                HttpServletResponse response)
            throws SQLException, IOException {

        int id = Integer.parseInt(
            request.getParameter("categoryId")
        );

        String name = request.getParameter("categoryName");
        String description = request.getParameter("description");

        if (name == null || name.trim().isEmpty()) {
            redirect(response, request, "invalidName");
            return;
        }

        Category oldCategory = categoryDAO.getCategoryById(id);

        if (oldCategory == null) {
            redirect(response, request, "notFound");
            return;
        }

        if (categoryDAO.existsCategoryName(name.trim(), id)) {
            redirect(response, request, "duplicate");
            return;
        }

        Category category = new Category(
            id,
            name.trim(),
            description,
            oldCategory.isStatus()
        );

        if (categoryDAO.updateCategory(category)) {
            redirect(response, request, "updated");
        } else {
            redirect(response, request, "failed");
        }
    }

    // AN / HIEN CATEGORY
    private void toggleCategoryStatus(HttpServletRequest request,
                                      HttpServletResponse response)
            throws SQLException, IOException {

        int id = Integer.parseInt(
            request.getParameter("categoryId")
        );

        Category category = categoryDAO.getCategoryById(id);

        if (category == null) {
            redirect(response, request, "notFound");
            return;
        }

        boolean newStatus = !category.isStatus();

        if (categoryDAO.updateStatus(id, newStatus)) {
            redirect(
                response,
                request,
                newStatus ? "activated" : "deactivated"
            );
        } else {
            redirect(response, request, "failed");
        }
    }

    // REDIRECT
    private void redirect(HttpServletResponse response,
                          HttpServletRequest request,
                          String message) throws IOException {

        response.sendRedirect(
            request.getContextPath()
            + "/admin/categories?message=" + message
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
