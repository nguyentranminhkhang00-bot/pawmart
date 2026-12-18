package vn.pawmart.model;

import java.sql.Date;

public class Voucher {

    public static final String TYPE_PERCENT = "PERCENT";
    public static final String TYPE_FIXED = "FIXED";

    private String id;
    private String code;
    private String name;
    private String discountType = TYPE_PERCENT;
    private int discountValue;
    private int minOrder;
    private Date startDate;
    private Date expiryDate;
    private Integer maxDiscountAmount;
    private Integer usageLimit;
    private Integer maxUsesPerCustomer;
    private boolean active;
    private int usedCount;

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

    public String getId() {
        return id;
    }

    public void setId(String id) {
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
