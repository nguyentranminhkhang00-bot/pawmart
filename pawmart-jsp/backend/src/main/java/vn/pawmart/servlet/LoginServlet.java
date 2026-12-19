package vn.pawmart.servlet;

import vn.pawmart.dao.UserDAO;
import vn.pawmart.model.User;
import vn.pawmart.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Đăng nhập: /login
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User current = (User) req.getSession().getAttribute("user");
        if (current != null) {
            resp.sendRedirect(req.getContextPath() + (current.isAdmin() ? "/admin" : "/"));
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String username = req.getParameter("username");
        if (username == null) {
            username = req.getParameter("email");
        }
        username = username == null ? "" : username.trim();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        // Khách hàng đăng nhập bằng email; quản trị viên đăng nhập bằng ManagerID (VD: AD001) hoặc tên.
        User user = userDAO.findByEmail(username);
        if (user == null) {
            user = userDAO.findManager(username);
        }

        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            req.setAttribute("error", "Tài khoản hoặc mật khẩu không đúng.");
            req.setAttribute("username", username);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession();
        session.setAttribute("user", user);
        session.setAttribute("message", "Xin chào " + user.getFullName() + "!");

        String next = req.getParameter("next");
        if ((next == null || next.isBlank()) && user.isAdmin()) {
            next = "/admin";
        }
        resp.sendRedirect(req.getContextPath() + safeNext(next));
    }

    /** Chỉ cho phép chuyển về đường dẫn nội bộ, tránh lỗi open redirect. */
    static String safeNext(String next) {
        if (next == null || next.isBlank() || !next.startsWith("/") || next.startsWith("//")) {
            return "/";
        }
        return next;
    }
}
