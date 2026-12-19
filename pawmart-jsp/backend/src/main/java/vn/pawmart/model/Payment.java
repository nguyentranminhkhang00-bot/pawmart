package vn.pawmart.model;

public class Payment {

    private String id;
    private String orderCode;
    private String paymentMethod; // COD hoặc BANK
    private int amount;
    private String status;        // PAID, PENDING, FAILED
    private String createdAt;
    private String paidAt;
    private String confirmedBy;

    public String getMethodLabel() {
        return "BANK".equals(paymentMethod) ? "Chuyển khoản ngân hàng" : "Thanh toán khi nhận hàng (COD)";
    }

    public String getStatusLabel() {
        if ("PAID".equals(status)) {
            return "Đã thanh toán";
        }
        if ("FAILED".equals(status)) {
            return "Thất bại";
        }
        return "Chờ thanh toán";
    }

    public boolean isBankTransfer() {
        return "BANK".equals(paymentMethod);
    }

    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(String paidAt) {
        this.paidAt = paidAt;
    }

    public String getConfirmedBy() {
        return confirmedBy;
    }

    public void setConfirmedBy(String confirmedBy) {
        this.confirmedBy = confirmedBy;
    }
}
