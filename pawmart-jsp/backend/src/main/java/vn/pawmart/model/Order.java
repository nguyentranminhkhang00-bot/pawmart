package vn.pawmart.model;

import java.util.ArrayList;
import java.util.List;

public class Order {

    private String orderCode;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String shippingAddress;
    private int subtotal;
    private String discountId;
    private String discountCodeSnapshot;
    private String discountNameSnapshot;
    private int discountAmount;
    private int total;
    private String status;
    private String note;
    private String paymentMethod;
    private String createdAt;
    private String updatedAt;
    private List<OrderItem> items = new ArrayList<>();

    public String getStatusLabel() {
        switch (status == null ? "" : status) {
            case "PENDING":    return "Chờ xác nhận";
            case "CONFIRMED":  return "Đã xác nhận";
            case "SHIPPING":   return "Đang giao";
            case "COMPLETED":  return "Hoàn thành";
            case "CANCELLED":  return "Đã huỷ";
            default:           return status;
        }
    }

    public String getPaymentLabel() {
        return "BANK".equals(paymentMethod) ? "Chuyển khoản" : "Thanh toán khi nhận hàng";
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(int subtotal) {
        this.subtotal = subtotal;
    }

    public String getDiscountId() {
        return discountId;
    }

    public void setDiscountId(String discountId) {
        this.discountId = discountId;
    }

    public String getDiscountCodeSnapshot() {
        return discountCodeSnapshot;
    }

    public void setDiscountCodeSnapshot(String discountCodeSnapshot) {
        this.discountCodeSnapshot = discountCodeSnapshot;
    }

    public String getDiscountNameSnapshot() {
        return discountNameSnapshot;
    }

    public void setDiscountNameSnapshot(String discountNameSnapshot) {
        this.discountNameSnapshot = discountNameSnapshot;
    }

    public int getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(int discountAmount) {
        this.discountAmount = discountAmount;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
