package vn.pawmart.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "vouchers")
public class Voucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String title;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VoucherType type = VoucherType.PERCENT;

    /** PERCENT: % giảm. FIXED: số tiền giảm (VND) */
    @Column(name = "discount_value", nullable = false)
    private long value;

    private long minOrder = 0;

    /** Giảm tối đa cho voucher PERCENT */
    private Long maxDiscount;

    private LocalDateTime startAt;
    private LocalDateTime endAt;

    private int usageLimit = 1000;
    private int usedCount = 0;
    private boolean active = true;

    public boolean isAvailable() {
        LocalDateTime now = LocalDateTime.now();
        return active
                && usedCount < usageLimit
                && (startAt == null || !now.isBefore(startAt))
                && (endAt == null || !now.isAfter(endAt));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public VoucherType getType() { return type; }
    public void setType(VoucherType type) { this.type = type; }
    public long getValue() { return value; }
    public void setValue(long value) { this.value = value; }
    public long getMinOrder() { return minOrder; }
    public void setMinOrder(long minOrder) { this.minOrder = minOrder; }
    public Long getMaxDiscount() { return maxDiscount; }
    public void setMaxDiscount(Long maxDiscount) { this.maxDiscount = maxDiscount; }
    public LocalDateTime getStartAt() { return startAt; }
    public void setStartAt(LocalDateTime startAt) { this.startAt = startAt; }
    public LocalDateTime getEndAt() { return endAt; }
    public void setEndAt(LocalDateTime endAt) { this.endAt = endAt; }
    public int getUsageLimit() { return usageLimit; }
    public void setUsageLimit(int usageLimit) { this.usageLimit = usageLimit; }
    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
