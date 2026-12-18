package vn.pawmart.util;

/**
 * Ma trận chuyển trạng thái đơn hàng dành cho admin (port từ DACS2):
 *   PENDING   -> CONFIRMED hoặc CANCELLED
 *   CONFIRMED -> SHIPPING
 *   SHIPPING  -> COMPLETED
 *   COMPLETED / CANCELLED: trạng thái kết thúc, không chuyển tiếp nữa.
 *
 * Khách chỉ được tự huỷ khi đơn đang PENDING (xử lý riêng ở OrderDAO.cancelPendingOrder).
 */
public final class OrderStatusRules {

    private OrderStatusRules() {
    }

    public static boolean canAdminTransition(String current, String target) {
        if (current == null || target == null) {
            return false;
        }
        switch (current) {
            case "PENDING":
                return "CONFIRMED".equals(target) || "CANCELLED".equals(target);
            case "CONFIRMED":
                return "SHIPPING".equals(target);
            case "SHIPPING":
                return "COMPLETED".equals(target);
            default:
                return false;
        }
    }
}
