package vn.pawmart.servlet;

import vn.pawmart.dao.AddressDAO;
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
import java.util.List;

/**
 * Trang tài khoản: /account
 *
 * GET  → thông tin cá nhân + sổ địa chỉ giao hàng + danh sách đơn hàng
 * POST → cập nhật họ tên / số điện thoại
 */
@WebServlet("/account")
public class AccountServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AddressDAO addressDAO = new AddressDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession().getAttribute("user");
        if (user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin");
            return;
        }

        List<Order> orders = orderDAO.findByCustomer(user.getId());
        int completedTotal = 0;
        for (Order order : orders) {
            if ("COMPLETED".equals(order.getStatus())) {
                completedTotal += order.getTotal();
            }
        }
        req.setAttribute("orders", orders);
        req.setAttribute("points", completedTotal / 10000);
        req.setAttribute("addresses", addressDAO.findByUser(user.getId()));
        req.getRequestDispatcher("/WEB-INF/views/account.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin");
            return;
        }

        String fullName = req.getParameter("fullName") == null ? "" : req.getParameter("fullName").trim();
        String phone = req.getParameter("phone") == null ? "" : req.getParameter("phone").trim();

        if (!fullName.isEmpty()) {
            userDAO.updateProfile(user.getId(), fullName, phone);
            user.setFullName(fullName);
            user.setPhone(phone);
            req.getSession().setAttribute("message", "Đã cập nhật thông tin cá nhân.");
        }

        resp.sendRedirect(req.getContextPath() + "/account");
    }
}
