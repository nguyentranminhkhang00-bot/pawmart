package vn.pawmart.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.pawmart.dto.OrderRequest;
import vn.pawmart.entity.AppUser;
import vn.pawmart.entity.Order;
import vn.pawmart.service.AuthService;
import vn.pawmart.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping
    public Order create(@AuthenticationPrincipal AppUser principal,
                        @Valid @RequestBody OrderRequest request) {
        AppUser user = authService.require(principal);
        return orderService.create(user, request);
    }

    @GetMapping
    public List<Order> mine(@AuthenticationPrincipal AppUser principal) {
        AppUser user = authService.require(principal);
        return orderService.mine(user.getId());
    }

    @GetMapping("/{code}")
    public Order detail(@AuthenticationPrincipal AppUser principal, @PathVariable String code) {
        AppUser user = authService.require(principal);
        return orderService.byCode(code, user);
    }

    @PostMapping("/{code}/cancel")
    public Order cancel(@AuthenticationPrincipal AppUser principal, @PathVariable String code) {
        AppUser user = authService.require(principal);
        return orderService.cancel(code, user);
    }
}
