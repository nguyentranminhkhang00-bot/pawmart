package vn.pawmart.servlet;

import vn.pawmart.dao.PaymentDAO;
import vn.pawmart.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Lịch sử thanh toán của khách: /payments
 * (AuthFilter bảo đảm đã đăng nhập)
 */
@WebServlet("/payments")
public class PaymentServlet extends HttpServlet {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession().getAttribute("user");
        req.setAttribute("payments", paymentDAO.findByUser(user.getId()));
        req.getRequestDispatcher("/WEB-INF/views/payments.jsp").forward(req, resp);
    }
}
