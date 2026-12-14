package vn.pawmart.model;

import java.sql.Date;

/**
 * Một mã giảm giá trong bảng vouchers.
 * Ví dụ: code "PAW10" giảm 10% cho đơn từ 200.000đ.
 */
public class Voucher {

    private int id;
    private String code;
    private int discountPercent;   // phần trăm được giảm trên tạm tính
    private int minOrder;          // đơn tối thiểu để dùng mã (0 = không cần)
    private Date expiryDate;       // hạn sử dụng, null = không hạn
    private boolean active;

    /** Số tiền được giảm theo mã này trên một tạm tính cho trước. */
    public int discountFor(int subtotal) {
        return subtotal * discountPercent / 100;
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

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public int getMinOrder() {
        return minOrder;
    }

    public void setMinOrder(int minOrder) {
        this.minOrder = minOrder;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
