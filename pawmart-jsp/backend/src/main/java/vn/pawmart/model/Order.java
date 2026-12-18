package vn.pawmart.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Đơn hàng (bảng orders) + danh sách sản phẩm trong đơn (order_items).
 */
public class Order {

    private int id;
    private String code;
    private int userId;
    private String receiverName;
    private String phone;
    private String address;
    private String note;
    private int subtotal;
    private int shippingFee;
    private String voucherCode;    // mã giảm giá đã dùng, null nếu không dùng
    private int discountAmount;    // số tiền mã giảm giá trừ đi
    private int pointsUsed;        // điểm đã tiêu ở đơn này (1 điểm = 1.000đ)
    private int total;
    private String status;        // PENDING, CONFIRMED, SHIPPING, COMPLETED, CANCELLED
    private String paymentMethod; // COD hoặc BANK_TRANSFER
    private String createdAt;
    private String updatedAt;     // lần đổi trạng thái gần nhất
    private List<OrderItem> items = new ArrayList<>();

    /** Nhãn tiếng Việt để hiển thị trên JSP. */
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
        return "BANK_TRANSFER".equals(paymentMethod) ? "Chuyển khoản" : "Thanh toán khi nhận hàng";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(int subtotal) {
        this.subtotal = subtotal;
    }

    public int getShippingFee() {
        return shippingFee;
    }

    public void setShippingFee(int shippingFee) {
        this.shippingFee = shippingFee;
    }

    public String getVoucherCode() {
        return voucherCode;
    }

    public void setVoucherCode(String voucherCode) {
        this.voucherCode = voucherCode;
    }

    public int getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(int discountAmount) {
        this.discountAmount = discountAmount;
    }

    public int getPointsUsed() {
        return pointsUsed;
    }

    public void setPointsUsed(int pointsUsed) {
        this.pointsUsed = pointsUsed;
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
