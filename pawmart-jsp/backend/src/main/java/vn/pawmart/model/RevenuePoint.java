package vn.pawmart.model;

/**
 * Một mốc doanh thu (theo ngày / tháng / năm) của các đơn đã hoàn thành.
 */
public class RevenuePoint {

    private String period;      // ví dụ: 18/12/2026, 12/2026, 2026
    private long amount;        // tổng tiền các đơn COMPLETED
    private long orderCount;    // số đơn COMPLETED

    public RevenuePoint(String period, long amount, long orderCount) {
        this.period = period;
        this.amount = amount;
        this.orderCount = orderCount;
    }

    public String getPeriod() {
        return period;
    }

    public long getAmount() {
        return amount;
    }

    public long getOrderCount() {
        return orderCount;
    }
}
