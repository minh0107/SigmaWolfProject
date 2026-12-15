/**
 * Date:2026/12/13
 * Description: Servlet handling Admin Dashboard & revenue statistics based on completed_at (/admin/dashboard)
 */
package controller;

import dao.DashboardDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.DashboardSummary;
import model.MonthlyRevenue;
import model.Order;
import model.TopProductStat;

public class AdminDashboardController extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);

        if (session == null) {
            System.out.println("Session khong ton tai");
            return false;
        }

        Object role = session.getAttribute("role");

        System.out.println("===== KIEM TRA ADMIN =====");
        System.out.println("User ID: " + session.getAttribute("userId"));
        System.out.println("Role: " + role);

        return role != null && "ADMIN".equalsIgnoreCase(role.toString());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản trị.");
            return;
        }

        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int selectedMonth = 0;

        String yearParam = req.getParameter("year");
        if (yearParam != null && !yearParam.isBlank()) {
            try {
                int parsedYear = Integer.parseInt(yearParam);
                if (parsedYear >= 2000 && parsedYear <= 2100) {
                    year = parsedYear;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        String monthParam = req.getParameter("month");
        if (monthParam != null && !monthParam.isBlank()) {
            try {
                int parsedMonth = Integer.parseInt(monthParam);
                if (parsedMonth >= 1 && parsedMonth <= 12) {
                    selectedMonth = parsedMonth;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        int kpiMonth = (selectedMonth > 0) ? selectedMonth : today.getMonthValue();
        Integer filterMonth = (selectedMonth > 0) ? selectedMonth : null;

        try {
            List<Integer> availableYears = dashboardDAO.getAvailableYears();
            if (!availableYears.contains(year)) {
                availableYears.add(0, year);
            }

            DashboardSummary summary = dashboardDAO.getSummary(year, kpiMonth);
            List<MonthlyRevenue> monthlyRevenues = dashboardDAO.getMonthlyRevenue(year);

            BigDecimal maxMonthlyRevenue = BigDecimal.ONE;
            for (MonthlyRevenue mr : monthlyRevenues) {
                if (mr.getRevenue().compareTo(maxMonthlyRevenue) > 0) {
                    maxMonthlyRevenue = mr.getRevenue();
                }
            }

            List<TopProductStat> topProducts = dashboardDAO.getTopSellingProducts(year, filterMonth, 10);
            List<Order> recentCompletedOrders = dashboardDAO.getRecentCompletedOrders(year, filterMonth, 10);

            req.setAttribute("selectedYear", year);
            req.setAttribute("selectedMonth", selectedMonth);
            req.setAttribute("kpiMonth", kpiMonth);
            req.setAttribute("availableYears", availableYears);
            req.setAttribute("summary", summary);
            req.setAttribute("monthlyRevenues", monthlyRevenues);
            req.setAttribute("maxMonthlyRevenue", maxMonthlyRevenue);
            req.setAttribute("topProducts", topProducts);
            req.setAttribute("recentCompletedOrders", recentCompletedOrders);

            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải thống kê Admin Dashboard", e);
        }
    }
}
