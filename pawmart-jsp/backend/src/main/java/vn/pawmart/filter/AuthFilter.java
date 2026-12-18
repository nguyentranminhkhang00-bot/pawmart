package vn.pawmart.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Chặn khách chưa đăng nhập khi vào giỏ → thanh toán, tài khoản, xem đơn.
 * Nếu chưa đăng nhập: chuyển sang /login?next=<trang muốn vào>.
 */
@WebFilter(urlPatterns = {"/checkout", "/account", "/account/*", "/orders", "/order-cancel", "/payments"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        boolean loggedIn = session != null && session.getAttribute("user") != null;
        if (loggedIn) {
            chain.doFilter(request, response);
            return;
        }

        String next = req.getRequestURI().substring(req.getContextPath().length());
        if (req.getQueryString() != null) {
            next += "?" + req.getQueryString();
        }
        resp.sendRedirect(req.getContextPath() + "/login?next=" + java.net.URLEncoder.encode(next, "UTF-8"));
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Không cần khởi tạo
    }

    @Override
    public void destroy() {
        // Không cần cleanup
    }
}
