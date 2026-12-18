package vn.pawmart.model;

/**
 * Một lần thanh toán của đơn hàng (bảng payments).
 * Hiện mỗi đơn tạo 1 bản ghi PENDING; admin xác nhận thủ công với chuyển khoản ngân hàng.
 */
public class Payment {

    private int id;
    private int orderId;
    private String orderCode;
    private String paymentMethod; // COD hoặc BANK_TRANSFER
    private int amount;
    private String status;        // PENDING, PAID
    private String paidAt;        // thời điểm xác nhận thanh toán
    private int confirmedById;
    private String confirmedBy;   // tên admin xác nhận
    private String createdAt;

    public String getMethodLabel() {
        return "BANK_TRANSFER".equals(paymentMethod) ? "Chuyển khoản ngân hàng" : "Thanh toán khi nhận hàng (COD)";
    }

    public String getStatusLabel() {
        if ("PAID".equals(status)) {
            return "Đã thanh toán";
        }
        if ("FAILED".equals(status)) {
            return "Thất bại";
        }
        if ("REFUNDED".equals(status)) {
            return "Đã hoàn tiền";
        }
        return "Chờ thanh toán";
    }

    public boolean isBankTransfer() {
        return "BANK_TRANSFER".equals(paymentMethod);
    }

    public boolean isPending() {
        return "PENDING".equals(status);
    }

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

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(String paidAt) {
        this.paidAt = paidAt;
    }

    public int getConfirmedById() {
        return confirmedById;
    }

    public void setConfirmedById(int confirmedById) {
        this.confirmedById = confirmedById;
    }

    public String getConfirmedBy() {
        return confirmedBy;
    }

    public void setConfirmedBy(String confirmedBy) {
        this.confirmedBy = confirmedBy;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
