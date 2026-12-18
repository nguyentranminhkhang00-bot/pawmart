package vn.pawmart.servlet;

import vn.pawmart.dao.OrderDAO;
import vn.pawmart.dao.UserDAO;
import vn.pawmart.model.Order;
import vn.pawmart.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Khách tự huỷ đơn hàng: POST /order-cancel (code=PM...)
 * Chỉ chủ đơn và chỉ khi đơn đang PENDING (chờ xác nhận).
 */
@WebServlet("/order-cancel")
public class OrderCancelServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession().getAttribute("user");
        String code = req.getParameter("code") == null ? "" : req.getParameter("code").trim();
        Order order = orderDAO.findByCode(code);

        if (order == null) {
            req.getSession().setAttribute("error", "Không tìm thấy đơn hàng.");
            resp.sendRedirect(req.getContextPath() + "/account");
            return;
        }
        if (order.getUserId() != user.getId()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền huỷ đơn hàng này");
            return;
        }
        if (!"PENDING".equals(order.getStatus())) {
            req.getSession().setAttribute("error", "Chỉ có thể tự huỷ đơn đang chờ xác nhận.");
            resp.sendRedirect(req.getContextPath() + "/orders?code=" + order.getCode());
            return;
        }

        boolean cancelled = orderDAO.cancelPendingOrder(order.getCode(), user.getId());
        if (cancelled) {
            // Đơn huỷ đã hoàn điểm vào DB → đọc lại để session hiển thị đúng ngay.
            UserDAO userDAO = new UserDAO();
            User freshUser = userDAO.findById(user.getId());
            if (freshUser != null) {
                req.getSession().setAttribute("user", freshUser);
            }
            req.getSession().setAttribute("message", "Đã huỷ đơn hàng " + order.getCode() + ".");
        } else {
            req.getSession().setAttribute("error",
                    "Không thể huỷ đơn vì trạng thái đơn vừa thay đổi. Vui lòng tải lại trang.");
        }
        resp.sendRedirect(req.getContextPath() + "/orders?code=" + order.getCode());
    }
}
