package vn.pawmart.servlet;

import vn.pawmart.dao.UserDAO;
import vn.pawmart.model.User;
import vn.pawmart.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Đăng ký tài khoản: /register
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String fullName = trim(req.getParameter("fullName"));
        String email = trim(req.getParameter("email"));
        String phone = trim(req.getParameter("phone"));
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        String confirm = req.getParameter("confirmPassword") == null ? "" : req.getParameter("confirmPassword");

        String error = null;
        if (fullName.isEmpty()) {
            error = "Vui lòng nhập họ tên.";
        } else if (!email.matches("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            error = "Email không hợp lệ.";
        } else if (password.length() < 6) {
            error = "Mật khẩu tối thiểu 6 ký tự.";
        } else if (!password.equals(confirm)) {
            error = "Mật khẩu nhập lại không khớp.";
        } else if (userDAO.findByEmail(email) != null) {
            error = "Email này đã được đăng ký.";
        }

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("formFullName", fullName);
            req.setAttribute("formEmail", email);
            req.setAttribute("formPhone", phone);
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setRole("CUSTOMER");
        userDAO.register(user);

        // Đăng nhập luôn sau khi đăng ký
        User saved = userDAO.findByEmail(email);
        req.getSession().setAttribute("user", saved);
        req.getSession().setAttribute("message", "Đăng ký thành công. Chào mừng bạn đến với PawMart!");
        resp.sendRedirect(req.getContextPath() + "/");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
