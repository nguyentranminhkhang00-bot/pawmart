package vn.pawmart.model;

import java.sql.Date;

/**
 * Một mã giảm giá trong bảng vouchers.
 *
 * discountType = "PERCENT": giảm discountValue % trên tạm tính.
 * discountType = "FIXED":   giảm thẳng discountValue đồng.
 * Có thể giới hạn thêm: đơn tối thiểu, giảm tối đa, ngày bắt đầu/kết thúc,
 * tổng số lượt dùng và số lượt tối đa của mỗi khách.
 */
public class Voucher {

    public static final String TYPE_PERCENT = "PERCENT";
    public static final String TYPE_FIXED = "FIXED";

    private int id;
    private String code;
    private String name;
    private String discountType = TYPE_PERCENT;
    private int discountPercent;   // giữ lại để tương thích dữ liệu cũ, = discountValue khi loại PERCENT
    private int discountValue;     // giá trị giảm: số % hoặc số tiền (đ)
    private int minOrder;          // đơn tối thiểu để dùng mã (0 = không cần)
    private Date startDate;        // ngày bắt đầu, null = dùng ngay
    private Date expiryDate;       // hạn sử dụng, null = không hạn
    private Integer maxDiscountAmount; // mức giảm tối đa (đ), null = không giới hạn
    private Integer usageLimit;        // tổng số lượt dùng tối đa, null = không giới hạn
    private Integer maxUsesPerCustomer; // số lượt tối đa mỗi khách, null = không giới hạn
    private boolean active;
    private int usedCount;         // số đơn chưa huỷ đã dùng mã này (chỉ để hiển thị ở admin)

    /**
     * Số tiền được giảm theo mã này trên một tạm tính cho trước.
     * Luôn làm tròn xuống (đồng) và không giảm quá giá trị đơn hàng.
     */
    public int discountFor(int subtotal) {
        int amount;
        if (TYPE_FIXED.equals(discountType)) {
            amount = discountValue;
        } else {
            amount = subtotal * discountValue / 100;
        }
        if (maxDiscountAmount != null && maxDiscountAmount > 0 && amount > maxDiscountAmount) {
            amount = maxDiscountAmount;
        }
        if (amount > subtotal) {
            amount = subtotal;
        }
        return Math.max(0, amount);
    }

    /** Chuỗi mô tả ngắn dùng ở trang chủ / trang voucher. */
    public String getDiscountLabel() {
        if (TYPE_FIXED.equals(discountType)) {
            String formatted = String.format("%,d", discountValue).replace(',', '.');
            return "Giảm " + formatted + "đ";
        }
        return "Giảm " + discountValue + "%";
    }

    public boolean isPercent() {
        return TYPE_PERCENT.equals(discountType);
    }

    public boolean isFixed() {
        return TYPE_FIXED.equals(discountType);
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public int getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(int discountValue) {
        this.discountValue = discountValue;
    }

    public int getMinOrder() {
        return minOrder;
    }

    public void setMinOrder(int minOrder) {
        this.minOrder = minOrder;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(Integer maxDiscountAmount) {
        this.maxDiscountAmount = maxDiscountAmount;
    }

    public Integer getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(Integer usageLimit) {
        this.usageLimit = usageLimit;
    }

    public Integer getMaxUsesPerCustomer() {
        return maxUsesPerCustomer;
    }

    public void setMaxUsesPerCustomer(Integer maxUsesPerCustomer) {
        this.maxUsesPerCustomer = maxUsesPerCustomer;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }
}
