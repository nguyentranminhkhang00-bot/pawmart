package vn.pawmart.servlet;

import vn.pawmart.dao.OrderDAO;
import vn.pawmart.dao.OrderNoteDAO;
import vn.pawmart.dao.PaymentDAO;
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
 *
 * Chỉ chủ đơn hoặc admin được xem.
 * - Khách: thấy trạng thái đơn, thông tin thanh toán, nút huỷ nếu đơn PENDING.
 * - Admin: thấy thêm ghi chú nội bộ + form thêm ghi chú + đổi trạng thái theo ma trận.
 */
@WebServlet("/orders")
public class OrderDetailServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final OrderNoteDAO orderNoteDAO = new OrderNoteDAO();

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

        if (!order.getCustomerId().equals(user.getId()) && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền xem đơn hàng này");
            return;
        }

        req.setAttribute("order", order);
        req.setAttribute("payment", paymentDAO.findByOrderCode(order.getOrderCode()));
        req.setAttribute("justCreated", "1".equals(req.getParameter("success")));

        // Ghi chú nội bộ chỉ dành cho admin, khách không được thấy.
        if (user.isAdmin()) {
            req.setAttribute("notes", orderNoteDAO.findByOrderCode(order.getOrderCode()));
        }

        req.getRequestDispatcher("/WEB-INF/views/order-detail.jsp").forward(req, resp);
    }
}
