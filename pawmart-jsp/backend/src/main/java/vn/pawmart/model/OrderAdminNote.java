package vn.pawmart.model;

/**
 * Ghi chú nội bộ của admin cho một đơn hàng (bảng order_admin_notes).
 * Chỉ thêm mới, không sửa/xoá để giữ lịch sử.
 */
public class OrderAdminNote {

    private int id;
    private int orderId;
    private int adminId;
    private String adminName;
    private String content;
    private String createdAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
