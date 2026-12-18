package vn.pawmart.model;

/**
 * Một dòng lịch sử xoá mềm sản phẩm (bảng product_delete_audit).
 * Lưu lại ai xoá, xoá sản phẩm nào, lúc nào và lý do (nếu có).
 */
public class ProductDeleteAudit {

    private int id;
    private int productId;
    private String productName;
    private int adminId;
    private String adminName;
    private String details;
    private String deletedAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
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

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(String deletedAt) {
        this.deletedAt = deletedAt;
    }
}
