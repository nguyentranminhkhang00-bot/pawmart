package vn.pawmart.servlet;

import vn.pawmart.dao.VariantDAO;
import vn.pawmart.model.CartLine;
import vn.pawmart.model.Variant;
import vn.pawmart.util.CartUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Giỏ hàng: /cart
 *
 * GET  → hiển thị giỏ
 * POST → action = add | update | remove | clear (theo biến thể variantId)
 *
 * Sau mỗi POST đều redirect về /cart (mô hình PRG: Post → Redirect → Get)
 * để F5 không bị gửi lại form.
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private final VariantDAO variantDAO = new VariantDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        Map<String, Integer> cart = CartUtil.getCart(session);
        List<CartLine> lines = CartUtil.getLines(cart, variantDAO);
        int subtotal = CartUtil.subtotal(lines);

        req.setAttribute("lines", lines);
        req.setAttribute("subtotal", subtotal);
        req.setAttribute("total", subtotal);
        req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        String variantId = req.getParameter("variantId") == null
                ? "" : req.getParameter("variantId").trim();
        Map<String, Integer> cart = CartUtil.getCart(req.getSession());

        if ("add".equals(action)) {
            Variant variant = variantDAO.findByVariantId(variantId);
            int quantity = Math.max(1, parseInt(req.getParameter("quantity")));
            boolean success = false;
            String message;

            if (variant != null && variant.isActive() && !variant.isOutOfStock()) {
                int current = cart.getOrDefault(variantId, 0);
                cart.put(variantId, current + quantity);
                message = "Đã thêm \"" + variant.getGoodName() + "\" vào giỏ hàng.";
                success = true;
                req.getSession().setAttribute("message", message);
            } else {
                message = "Sản phẩm không còn được bán hoặc đã hết hàng.";
                req.getSession().setAttribute("error", message);
            }

            // Nếu là AJAX (fetch), trả về JSON thay vì redirect
            if ("XMLHttpRequest".equals(req.getHeader("X-Requested-With"))) {
                resp.setContentType("application/json");
                resp.setCharacterEncoding("UTF-8");
                int count = CartUtil.totalQuantity(cart);
                resp.getWriter().write(String.format(
                        "{\"status\":\"%s\", \"message\":\"%s\", \"cartCount\":%d}",
                        success ? "success" : "error", jsonEscape(message), count));
                return;
            }
        } else if ("update".equals(action)) {
            int quantity = parseInt(req.getParameter("quantity"));
            Variant variant = variantDAO.findByVariantId(variantId);
            if (variant != null && variant.isActive() && !variant.isOutOfStock() && quantity > 0) {
                cart.put(variantId, quantity);
            } else {
                cart.remove(variantId);
            }
        } else if ("remove".equals(action)) {
            cart.remove(variantId);
            req.getSession().setAttribute("message", "Đã xoá sản phẩm khỏi giỏ hàng.");
        } else if ("clear".equals(action)) {
            cart.clear();
        }

        resp.sendRedirect(req.getContextPath() + "/cart");
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value == null ? "0" : value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Escape chuỗi để trả về JSON hợp lệ (tên sản phẩm có thể chứa dấu ngoặc kép). */
    private String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }
}
