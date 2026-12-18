package vn.pawmart.util;

import vn.pawmart.dao.VariantDAO;
import vn.pawmart.model.CartLine;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Giỏ hàng nằm trong session dưới dạng Map<variantId, quantity>.
 * (Không lưu database vì giỏ chỉ là tạm thời; đơn hàng mới lưu database.)
 */
public final class CartUtil {

    private CartUtil() {
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Integer> getCart(HttpSession session) {
        Object cart = session.getAttribute("cart");
        if (cart instanceof Map) {
            return (Map<String, Integer>) cart;
        }
        Map<String, Integer> newCart = new LinkedHashMap<>();
        session.setAttribute("cart", newCart);
        return newCart;
    }

    /** Chuyển Map<variantId, số lượng> thành danh sách dòng có đủ tên, ảnh, giá để hiển thị. */
    public static List<CartLine> getLines(Map<String, Integer> cart, VariantDAO variantDAO) {
        List<CartLine> lines = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            lines.add(new CartLine(variantDAO.findByVariantId(entry.getKey()), entry.getValue()));
        }
        // Lọc các dòng biến thể không còn tồn tại / đã tắt.
        lines.removeIf(line -> line.getVariant() == null);
        return lines;
    }

    public static int subtotal(List<CartLine> lines) {
        int total = 0;
        for (CartLine line : lines) {
            total += line.getLineTotal();
        }
        return total;
    }

    public static int totalQuantity(Map<String, Integer> cart) {
        int count = 0;
        for (Integer qty : cart.values()) {
            count += qty;
        }
        return count;
    }
}
