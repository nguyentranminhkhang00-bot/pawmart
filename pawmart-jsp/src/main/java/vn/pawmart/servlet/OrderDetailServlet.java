package vn.pawmart.servlet;

import vn.pawmart.dao.OrderDAO;
import vn.pawmart.model.Order;
import vn.pawmart.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Xem một đơn hàng: /orders?code=PM...
 * Chỉ chủ đơn hoặc admin được xem.
 */
@WebServlet("/orders")
public class OrderDetailServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String code = req.getParameter("code");
        Order order = orderDAO.findByCode(code == null ? "" : code.trim());
        User user = (User) req.getSession().getAttribute("user");

        if (order == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            req.getRequestDispatcher("/WEB-INF/views/404.jsp").forward(req, resp);
            return;
        }

        if (order.getUserId() != user.getId() && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền xem đơn hàng này");
            return;
        }

        req.setAttribute("order", order);
        req.setAttribute("justCreated", "1".equals(req.getParameter("success")));
        req.getRequestDispatcher("/WEB-INF/views/order-detail.jsp").forward(req, resp);
    }
}
