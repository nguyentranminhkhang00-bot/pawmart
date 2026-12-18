package vn.pawmart.servlet;

import vn.pawmart.dao.ProductDAO;
import vn.pawmart.model.CartLine;
import vn.pawmart.model.Product;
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
 * POST → action = add | update | remove | clear
 *
 * Sau mỗi POST đều redirect về /cart (mô hình PRG: Post → Redirect → Get)
 * để F5 không bị gửi lại form.
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        Map<Integer, Integer> cart = CartUtil.getCart(session);
        List<CartLine> lines = CartUtil.getLines(cart, productDAO);
        int subtotal = CartUtil.subtotal(lines);

        req.setAttribute("lines", lines);
        req.setAttribute("subtotal", subtotal);
        req.setAttribute("shippingFee", CartUtil.shippingFee(subtotal));
        req.setAttribute("total", subtotal + CartUtil.shippingFee(subtotal));
        req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        int productId = Integer.parseInt(req.getParameter("productId") == null ? "0" : req.getParameter("productId"));
        Map<Integer, Integer> cart = CartUtil.getCart(req.getSession());

        if ("add".equals(action)) {
            Product product = productDAO.findById(productId);
            int quantity = Math.max(1, parseInt(req.getParameter("quantity")));
            if (product != null && product.isActive() && !product.isDeleted() && product.getStock() > 0) {
                int current = cart.getOrDefault(productId, 0);
                int newQty = Math.min(current + quantity, product.getStock());
                cart.put(productId, newQty);
                req.getSession().setAttribute("message", "Đã thêm \"" + product.getName() + "\" vào giỏ hàng.");
            } else {
                req.getSession().setAttribute("error", "Sản phẩm không còn được bán hoặc đã hết hàng.");
            }
        } else if ("update".equals(action)) {
            int quantity = parseInt(req.getParameter("quantity"));
            Product product = productDAO.findById(productId);
            if (product != null && product.isActive() && !product.isDeleted() && quantity > 0) {
                cart.put(productId, Math.min(quantity, product.getStock()));
            } else {
                cart.remove(productId);
            }
        } else if ("remove".equals(action)) {
            cart.remove(productId);
            req.getSession().setAttribute("message", "Đã xoá sản phẩm khỏi giỏ hàng.");
        } else if ("clear".equals(action)) {
            cart.clear();
        }

        resp.sendRedirect(req.getContextPath() + "/cart");
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }
}
