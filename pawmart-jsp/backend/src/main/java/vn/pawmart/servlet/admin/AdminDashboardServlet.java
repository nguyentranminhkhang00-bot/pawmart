package vn.pawmart.servlet.admin;

import vn.pawmart.dao.OrderDAO;
import vn.pawmart.dao.ProductDAO;
import vn.pawmart.dao.UserDAO;
import vn.pawmart.model.Order;
import vn.pawmart.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Dashboard quản trị: /admin?year=2026
 *
 * Hiển thị:
 *   - Doanh thu chỉ tính đơn COMPLETED: tổng, theo ngày/tháng của năm chọn, theo năm.
 *   - Số đơn theo trạng thái (PENDING/CONFIRMED/SHIPPING/COMPLETED/CANCELLED).
 *   - Thống kê sản phẩm: tổng, đang bán, ngừng bán, đã xoá mềm + top bán chạy.
 *   - 5 đơn mới nhất.
 */
@WebServlet("/admin")
public class AdminDashboardServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int currentYear = LocalDate.now().getYear();
        int year = WebUtil.parseInt(req.getParameter("year"), currentYear);
        if (year < 2000 || year > 2100) {
            year = currentYear;
        }

        List<Order> recentOrders = orderDAO.findAll(null);
        if (recentOrders.size() > 5) {
            recentOrders = recentOrders.subList(0, 5);
        }

        // --- Thẻ tổng quan ---
        req.setAttribute("productCount", productDAO.countAll());
        req.setAttribute("productTotalCount", productDAO.countTotal());
        req.setAttribute("productActiveCount", productDAO.countActiveOnSale());
        req.setAttribute("productDeletedCount", productDAO.countDeleted());
        req.setAttribute("orderCount", orderDAO.countAll());
        req.setAttribute("customerCount", userDAO.countCustomers());
        req.setAttribute("revenue", orderDAO.totalRevenue());
        req.setAttribute("statusCounts", orderDAO.statusCounts());
        req.setAttribute("recentOrders", recentOrders);
        req.setAttribute("topProducts", productDAO.findTopSelling(5));

        // --- Doanh thu (chỉ đơn COMPLETED) ---
        req.setAttribute("year", year);
        req.setAttribute("revenueByDay", orderDAO.revenueByDay(year));
        req.setAttribute("revenueByMonth", orderDAO.revenueByMonth(year));
        req.setAttribute("revenueByYear", orderDAO.revenueByYear());

        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
