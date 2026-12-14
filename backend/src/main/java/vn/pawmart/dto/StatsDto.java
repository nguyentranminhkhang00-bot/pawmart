package vn.pawmart.dto;

import java.util.List;

public record StatsDto(
        long revenue,
        long orderCount,
        long productCount,
        long customerCount,
        long pendingOrders,
        List<StatusCount> statusCounts,
        List<MonthlyPoint> monthlyRevenue,
        List<TopProduct> topProducts
) {
    public record StatusCount(String status, long count) {}
    public record MonthlyPoint(String month, long revenue) {}
    public record TopProduct(Long id, String name, String image, int soldCount, long price) {}
}
