package vn.pawmart.servlet;

import vn.pawmart.dao.AddressDAO;
import vn.pawmart.model.User;
import vn.pawmart.model.UserAddress;
import vn.pawmart.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Sổ địa chỉ giao hàng của khách: POST /account/addresses
 *   action = add     → thêm địa chỉ mới
 *   action = delete  → xoá địa chỉ của chính mình
 *   action = default → đặt làm địa chỉ mặc định
 *
 * Sau mỗi thao tác quay lại trang tài khoản (mục Sổ địa chỉ).
 */
@WebServlet("/account/addresses")
public class AddressServlet extends HttpServlet {

    private final AddressDAO addressDAO = new AddressDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/account#addresses");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");
        String id = req.getParameter("id") == null ? "" : req.getParameter("id").trim();

        if ("delete".equals(action)) {
            boolean ok = addressDAO.delete(id, user.getId());
            req.getSession().setAttribute(ok ? "message" : "error",
                    ok ? "Đã xoá địa chỉ giao hàng." : "Không tìm thấy địa chỉ cần xoá.");
        } else if ("default".equals(action)) {
            boolean ok = addressDAO.setDefault(id, user.getId());
            req.getSession().setAttribute(ok ? "message" : "error",
                    ok ? "Đã đặt địa chỉ mặc định." : "Không tìm thấy địa chỉ.");
        } else {
            String receiverName = trim(req.getParameter("receiverName"));
            String phone = trim(req.getParameter("phone"));
            String address = trim(req.getParameter("address"));

            if (receiverName.isEmpty() || !phone.matches("0\\d{9,10}") || address.isEmpty()) {
                req.getSession().setAttribute("error",
                        "Vui lòng nhập đủ tên người nhận, số điện thoại hợp lệ (10-11 số) và địa chỉ.");
            } else {
                UserAddress a = new UserAddress();
                a.setUserId(user.getId());
                a.setReceiverName(receiverName);
                a.setPhone(phone);
                a.setAddress(address);
                a.setDefaultAddress("true".equals(req.getParameter("isDefault")));
                addressDAO.insert(a);
                req.getSession().setAttribute("message", "Đã thêm địa chỉ giao hàng mới.");
            }
        }

        resp.sendRedirect(req.getContextPath() + "/account#addresses");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
