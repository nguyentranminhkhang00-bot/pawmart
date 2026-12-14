package vn.pawmart.util;

import vn.pawmart.dao.ProductDAO;
import vn.pawmart.model.CartLine;
import vn.pawmart.model.Product;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Giỏ hàng nằm trong session dưới dạng Map<productId, quantity>.
 * (Không lưu database vì giỏ chỉ là tạm thời; đơn hàng mới lưu database.)
 */
public final class CartUtil {

    public static final int FREE_SHIPPING_FROM = 500_000;
    public static final int SHIPPING_FEE = 25_000;

    private CartUtil() {
    }

    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> getCart(HttpSession session) {
        Object cart = session.getAttribute("cart");
        if (cart instanceof Map) {
            return (Map<Integer, Integer>) cart;
        }
        Map<Integer, Integer> newCart = new LinkedHashMap<>();
        session.setAttribute("cart", newCart);
        return newCart;
    }

    /** Chuyển Map<id, số lượng> thành danh sách dòng có đủ tên, ảnh, giá để hiển thị. */
    public static List<CartLine> getLines(Map<Integer, Integer> cart, ProductDAO productDAO) {
        List<CartLine> lines = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product product = productDAO.findById(entry.getKey());
            if (product != null) {
                lines.add(new CartLine(product, entry.getValue()));
            }
        }
        return lines;
    }

    public static int subtotal(List<CartLine> lines) {
        int total = 0;
        for (CartLine line : lines) {
            total += line.getLineTotal();
        }
        return total;
    }

    public static int shippingFee(int subtotal) {
        return subtotal >= FREE_SHIPPING_FROM ? 0 : SHIPPING_FEE;
    }

    public static int totalQuantity(Map<Integer, Integer> cart) {
        int count = 0;
        for (Integer qty : cart.values()) {
            count += qty;
        }
        return count;
    }
}
