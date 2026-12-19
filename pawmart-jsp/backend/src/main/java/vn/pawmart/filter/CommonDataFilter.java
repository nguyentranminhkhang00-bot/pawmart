package vn.pawmart.filter;

import vn.pawmart.dao.CategoryDAO;
import vn.pawmart.dao.ProductDAO;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Map;

/**
 * Dữ liệu dùng ở MỌI trang (header, footer):
 *   - danh sách danh mục cho menu
 *   - số lượng sản phẩm trong giỏ để hiện badge
 *   - tên sản phẩm để gợi ý tự điền cho ô tìm kiếm
 *
 * Nhờ filter này các servlet không phải set lại 2 thứ trên ở từng trang.
 */
@WebFilter("/*")
public class CommonDataFilter implements Filter {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Khởi tạo filter
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        // Bỏ qua file tĩnh cho nhẹ
        if (path.startsWith("/assets/") || path.startsWith("/images/") || path.equals("/favicon.ico")) {
            chain.doFilter(request, response);
            return;
        }

        req.setAttribute("categories", categoryDAO.findAll());
        req.setAttribute("searchNames", productDAO.findProductNames());
        req.setAttribute("searchNamesJson", toJsonArray(productDAO.findProductNames()));

        int cartCount = 0;
        Object cart = req.getSession().getAttribute("cart");
        if (cart instanceof Map) {
            for (Object value : ((Map<?, ?>) cart).values()) {
                cartCount += (Integer) value;
            }
        }
        req.setAttribute("cartCount", cartCount);

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup
    }

    /** Dàn List<String> thành mảng JSON (escape " và \ trong mỗi phần tử). */
    private static String toJsonArray(java.util.List<String> names) {
        if (names == null) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"');
            sb.append(names.get(i) == null ? "" : names.get(i)
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\""));
            sb.append('"');
        }
        return sb.append(']').toString();
    }
}
