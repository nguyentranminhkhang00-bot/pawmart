package vn.pawmart.servlet.admin;

import vn.pawmart.dao.OrderDAO;
import vn.pawmart.dao.ProductDAO;
import vn.pawmart.dao.UserDAO;
import vn.pawmart.model.Order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Dashboard quản trị: /admin
 * Hiện vài con số tổng quan + 5 đơn mới nhất.
 */
@WebServlet("/admin")
public class AdminDashboardServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        List<Order> recentOrders = orderDAO.findAll(null);
        if (recentOrders.size() > 5) {
            recentOrders = recentOrders.subList(0, 5);
        }

        req.setAttribute("productCount", productDAO.count(null, null, null));
        req.setAttribute("orderCount", orderDAO.countAll());
        req.setAttribute("customerCount", userDAO.countCustomers());
        req.setAttribute("revenue", orderDAO.totalRevenue());
        req.setAttribute("statusCounts", orderDAO.statusCounts());
        req.setAttribute("recentOrders", recentOrders);

        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
