package vn.pawmart.controller;

import org.springframework.web.bind.annotation.*;
import vn.pawmart.dto.StatusRequest;
import vn.pawmart.entity.Order;
import vn.pawmart.entity.OrderStatus;
import vn.pawmart.repository.OrderRepository;
import vn.pawmart.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public AdminOrderController(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @GetMapping
    public List<Order> list(@RequestParam(required = false) OrderStatus status) {
        return status == null
                ? orderRepository.findAllByOrderByCreatedAtDesc()
                : orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @PatchMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return orderService.updateStatus(id, request.status());
    }
}
