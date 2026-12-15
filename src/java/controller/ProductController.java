/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.ProductDAO;
import dal.BrandDAO;
import dal.CategoryDAO;

import model.Product;
import model.Brand;
import model.Category;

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
 * Description: quan ly san pham
 */

public class ProductController extends HttpServlet {
   private ProductDAO productDAO;
    private BrandDAO brandDAO;
    private CategoryDAO categoryDAO;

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
            out.println("<title>Servlet ProductController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ProductController at " + request.getContextPath () + "</h1>");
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

        String action = request.getParameter("action");

        try {
            if ("create".equals(action)) {
                showProductForm(request, response, null);

            } else if ("edit".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("id")
                );

                Product product = productDAO.getProductById(id);

                if (product == null) {
                    response.sendRedirect(
                        request.getContextPath()
                        + "/admin/products?message=notFound"
                    );
                    return;
                }

                showProductForm(request, response, product);

            } else if ("variants".equals(action)) {

                String id = request.getParameter("id");

                    response.sendRedirect(
                        request.getContextPath()
                        + "/admin/product-variants?id=" + id
                                );

            } else {
                showProductList(request, response);
            }

        } catch (NumberFormatException e) {
            response.sendRedirect(
                request.getContextPath()
                + "/admin/products?message=invalidId"
            );

        } catch (SQLException e) {
            throw new ServletException(
                "Khong the xu ly san pham.", e
            );
        }
    }

    // Hien thi danh sach san pham
    private void showProductList(HttpServletRequest request,
                                 HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String brandIdParam = request.getParameter("brandId");
        String categoryIdParam = request.getParameter("categoryId");
        String statusParam = request.getParameter("status");

        List<Product> products =
                productDAO.getAllProductsForAdmin();

        if (keyword != null && !keyword.trim().isEmpty()) {

            String search = keyword.trim().toLowerCase();

            products.removeIf(p ->
                p.getProductName() == null
                || !p.getProductName().toLowerCase().contains(search)
            );
        }

        if (brandIdParam != null && !brandIdParam.isEmpty()) {

            int brandId = Integer.parseInt(brandIdParam);

            products.removeIf(p -> p.getBrandId() != brandId);
        }

        if (categoryIdParam != null
                && !categoryIdParam.isEmpty()) {

            int categoryId = Integer.parseInt(categoryIdParam);

            products.removeIf(
                p -> p.getCategoryId() != categoryId
            );
        }

        if ("1".equals(statusParam)) {
            products.removeIf(p -> !p.isStatus());

        } else if ("0".equals(statusParam)) {
            products.removeIf(Product::isStatus);
        }

        request.setAttribute("products", products);
        request.setAttribute("brands", brandDAO.getAllBrands());
        request.setAttribute(
            "categories", categoryDAO.getAllCategories()
        );

        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedBrand", brandIdParam);
        request.setAttribute("selectedCategory", categoryIdParam);
        request.setAttribute("selectedStatus", statusParam);

        request.getRequestDispatcher(
            "/admin/product-list.jsp"
        ).forward(request, response);
    }

    // Hien thi form them / sua
    private void showProductForm(HttpServletRequest request,
                                 HttpServletResponse response,
                                 Product product)
            throws SQLException, ServletException, IOException {

        List<Brand> brands = brandDAO.getAllBrands();

        List<Category> categories =
                categoryDAO.getAllCategories();

        request.setAttribute("brands", brands);
        request.setAttribute("categories", categories);
        request.setAttribute("product", product);

        request.getRequestDispatcher(
            "/admin/product-form.jsp"
        ).forward(request, response);
    }

    // POST: Them hoac sua san pham
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            if ("create".equals(action)) {
                createProduct(request, response);

            } else if ("update".equals(action)) {
                updateProduct(request, response);

            } else {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Action khong hop le."
                );
            }

        } catch (NumberFormatException e) {
            response.sendRedirect(
                request.getContextPath()
                + "/admin/products?message=invalidNumber"
            );

        } catch (IllegalArgumentException e) {
            response.sendRedirect(
                request.getContextPath()
                + "/admin/products?message=invalidData"
            );

        } catch (SQLException e) {
            // Bao loi trung UNIQUE INDEX hoac loi SQL
            if (e.getErrorCode() == 2601
                    || e.getErrorCode() == 2627) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/admin/products?message=duplicate"
                );
            } else {
                throw new ServletException(
                    "Loi khi luu san pham.", e
                );
            }
        }
    }

    // Doc du lieu tu form
    private Product readProductForm(HttpServletRequest request) {

        String name = request.getParameter("productName");
        String color = request.getParameter("color");
        String storage = request.getParameter("storage");

        if (name == null || name.trim().isEmpty()
                || color == null || color.trim().isEmpty()
                || storage == null || storage.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Ten, mau sac va dung luong khong duoc de trong."
            );
        }

        Product product = new Product();

        product.setBrandId(
            Integer.parseInt(request.getParameter("brandId"))
        );

        product.setCategoryId(
            Integer.parseInt(request.getParameter("categoryId"))
        );

        product.setProductName(name.trim());
        product.setDescription(request.getParameter("description"));
        product.setColor(color.trim());
        product.setStorage(storage.trim());

        BigDecimal price = new BigDecimal(
            request.getParameter("price")
        );

        String originalPriceParam =
                request.getParameter("originalPrice");

        BigDecimal originalPrice = null;

        if (originalPriceParam != null
                && !originalPriceParam.trim().isEmpty()) {

            originalPrice = new BigDecimal(
                originalPriceParam.trim()
            );
        }

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Gia ban khong hop le.");
        }

        if (originalPrice != null
                && originalPrice.compareTo(price) < 0) {

            throw new IllegalArgumentException(
                "Gia goc phai lon hon hoac bang gia ban."
            );
        }

        int stock = Integer.parseInt(
            request.getParameter("stockQuantity")
        );

        if (stock < 0) {
            throw new IllegalArgumentException(
                "Ton kho khong duoc am."
            );
        }

        product.setPrice(price);
        product.setOriginalPrice(originalPrice);
        product.setStockQuantity(stock);

        product.setImageUrl(
            request.getParameter("imageUrl")
        );

        product.setStatus(
            "true".equals(request.getParameter("status"))
        );

        product.setFeatured(
            "true".equals(request.getParameter("featured"))
        );

        return product;
    }

    // CREATE
    private void createProduct(HttpServletRequest request,
                               HttpServletResponse response)
            throws SQLException, IOException {

        Product product = readProductForm(request);

        if (productDAO.existsVariant(
                product.getBrandId(),
                product.getProductName(),
                product.getColor(),
                product.getStorage())) {

            redirect(response, request, "duplicate");
            return;
        }

        int productId = productDAO.insertProduct(product);

        redirect(
            response,
            request,
            productId > 0 ? "created" : "failed"
        );
    }

    // UPDATE
    private void updateProduct(HttpServletRequest request,
                               HttpServletResponse response)
            throws SQLException, IOException {

        int id = Integer.parseInt(
            request.getParameter("productId")
        );

        Product oldProduct = productDAO.getProductById(id);

        if (oldProduct == null) {
            redirect(response, request, "notFound");
            return;
        }

        Product product = readProductForm(request);

        product.setProductId(id);

        if (productDAO.existsVariant(
                product.getBrandId(),
                product.getProductName(),
                product.getColor(),
                product.getStorage(),
                id)) {

            redirect(response, request, "duplicate");
            return;
        }

        boolean updated = productDAO.updateProduct(product);

        redirect(
            response,
            request,
            updated ? "updated" : "failed"
        );
    }

    private void redirect(HttpServletResponse response,
                          HttpServletRequest request,
                          String message) throws IOException {

        response.sendRedirect(
            request.getContextPath()
            + "/admin/products?message=" + message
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
