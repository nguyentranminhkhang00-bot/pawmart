package vn.pawmart.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.pawmart.dto.StatsDto;
import vn.pawmart.entity.Order;
import vn.pawmart.entity.OrderStatus;
import vn.pawmart.entity.Product;
import vn.pawmart.entity.Role;
import vn.pawmart.repository.OrderRepository;
import vn.pawmart.repository.ProductRepository;
import vn.pawmart.repository.UserRepository;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;

    public StatsService(OrderRepository orders, ProductRepository products, UserRepository users) {
        this.orders = orders;
        this.products = products;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public StatsDto overview() {
        long revenue = orders.totalRevenue();
        long orderCount = orders.count();
        long pending = orders.countByStatus(OrderStatus.PENDING);

        List<StatsDto.StatusCount> statusCounts = new ArrayList<>();
        for (Object[] row : orders.countGroupByStatus()) {
            statusCounts.add(new StatsDto.StatusCount(((OrderStatus) row[0]).name(), (Long) row[1]));
        }

        List<Order> all = orders.findAll();
        Map<YearMonth, Long> monthly = new LinkedHashMap<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            monthly.put(current.minusMonths(i), 0L);
        }
        for (Order o : all) {
            if (o.getStatus() == OrderStatus.CANCELLED) continue;
            YearMonth ym = YearMonth.from(o.getCreatedAt());
            if (monthly.containsKey(ym)) {
                monthly.merge(ym, o.getTotal(), Long::sum);
            }
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/yyyy");
        List<StatsDto.MonthlyPoint> monthlyPoints = monthly.entrySet().stream()
                .map(e -> new StatsDto.MonthlyPoint(e.getKey().format(fmt), e.getValue()))
                .toList();

        List<Product> top = products.findAll(
                        (r, q, cb) -> cb.isTrue(r.get("active")),
                        PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "soldCount")))
                .getContent();
        List<StatsDto.TopProduct> topProducts = top.stream()
                .map(p -> new StatsDto.TopProduct(p.getId(), p.getName(), p.getImage(),
                        p.getSoldCount(), p.getSalePrice() != null ? p.getSalePrice() : p.getPrice()))
                .toList();

        return new StatsDto(
                revenue,
                orderCount,
                products.countByActiveTrue(),
                users.countByRole(Role.CUSTOMER),
                pending,
                statusCounts,
                monthlyPoints,
                topProducts
        );
    }
}
