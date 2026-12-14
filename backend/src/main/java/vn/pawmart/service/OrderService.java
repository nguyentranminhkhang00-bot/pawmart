package vn.pawmart.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.pawmart.dto.CartItemRequest;
import vn.pawmart.dto.OrderRequest;
import vn.pawmart.entity.*;
import vn.pawmart.exception.ApiException;
import vn.pawmart.repository.OrderRepository;
import vn.pawmart.repository.ProductRepository;
import vn.pawmart.repository.UserRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;
    private final VoucherService voucherService;

    @Value("${app.shipping.free-threshold}")
    private long freeThreshold;

    @Value("${app.shipping.fee}")
    private long shippingFee;

    public OrderService(OrderRepository orders, ProductRepository products,
                        UserRepository users, VoucherService voucherService) {
        this.orders = orders;
        this.products = products;
        this.users = users;
        this.voucherService = voucherService;
    }

    @Transactional
    public Order create(AppUser principal, OrderRequest req) {
        AppUser user = users.findById(principal.getId())
                .orElseThrow(() -> ApiException.unauthorized("Tài khoản không tồn tại"));

        List<OrderItem> items = new ArrayList<>();
        long subtotal = 0;

        for (CartItemRequest line : req.items()) {
            Product product = products.findById(line.productId())
                    .orElseThrow(() -> ApiException.badRequest("Sản phẩm không còn tồn tại"));
            if (!product.isActive()) {
                throw ApiException.badRequest("Sản phẩm \"" + product.getName() + "\" đã ngừng bán");
            }
            if (product.getStock() < line.quantity()) {
                throw ApiException.badRequest("Sản phẩm \"" + product.getName() + "\" chỉ còn " + product.getStock() + " trong kho");
            }
            long unitPrice = product.getSalePrice() != null ? product.getSalePrice() : product.getPrice();
            long lineTotal = unitPrice * line.quantity();
            subtotal += lineTotal;

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setImage(product.getImage());
            item.setUnit(product.getUnit());
            item.setUnitPrice(unitPrice);
            item.setQuantity(line.quantity());
            item.setLineTotal(lineTotal);
            items.add(item);
        }

        long discount = 0;
        Voucher voucher = null;
        if (req.voucherCode() != null && !req.voucherCode().isBlank()) {
            VoucherService.DiscountResult result = voucherService.validate(req.voucherCode(), subtotal);
            discount = result.discount();
            voucher = result.voucher();
        }

        long shipping = subtotal >= freeThreshold ? 0 : shippingFee;
        long total = Math.max(subtotal - discount, 0) + shipping;

        Order order = new Order();
        order.setCode(nextCode());
        order.setUser(user);
        order.setCustomerName(user.getFullName());
        order.setCustomerEmail(user.getEmail());
        order.setReceiverName(req.receiverName().trim());
        order.setPhone(req.phone().trim());
        order.setAddress(req.address().trim());
        order.setNote(req.note());
        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setShippingFee(shipping);
        order.setTotal(total);
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentMethod(req.paymentMethod() != null ? req.paymentMethod() : PaymentMethod.COD);
        if (voucher != null) {
            order.setVoucherCode(voucher.getCode());
            voucherService.markUsed(voucher);
        }
        items.forEach(order::addItem);

        // Trừ tồn kho và tăng lượt bán
        for (OrderItem item : items) {
            products.findById(item.getProductId()).ifPresent(p -> {
                p.setStock(Math.max(p.getStock() - item.getQuantity(), 0));
                p.setSoldCount(p.getSoldCount() + item.getQuantity());
                products.save(p);
            });
        }

        // Tích điểm: 10.000đ = 1 điểm
        user.setPoints(user.getPoints() + (int) (total / 10000));
        users.save(user);

        return orders.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> mine(Long userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public Order byCode(String code, AppUser principal) {
        Order order = orders.findByCode(code)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy đơn hàng"));
        boolean isOwner = order.getUser() != null && order.getUser().getId().equals(principal.getId());
        if (!isOwner && principal.getRole() != Role.ADMIN) {
            throw new ApiException(org.springframework.http.HttpStatus.FORBIDDEN, "Bạn không có quyền xem đơn hàng này");
        }
        return order;
    }

    @Transactional
    public Order cancel(String code, AppUser principal) {
        Order order = byCode(code, principal);
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw ApiException.badRequest("Chỉ có thể huỷ đơn đang chờ xử lý hoặc đã xác nhận");
        }
        restoreStock(order);
        order.setStatus(OrderStatus.CANCELLED);
        return orders.save(order);
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus status) {
        Order order = orders.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy đơn hàng"));
        if (status == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
            restoreStock(order);
        }
        order.setStatus(status);
        return orders.save(order);
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            if (item.getProductId() == null) continue;
            products.findById(item.getProductId()).ifPresent(p -> {
                p.setStock(p.getStock() + item.getQuantity());
                p.setSoldCount(Math.max(p.getSoldCount() - item.getQuantity(), 0));
                products.save(p);
            });
        }
    }

    private String nextCode() {
        for (int i = 0; i < 10; i++) {
            String code = "PM" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                    + ThreadLocalRandom.current().nextInt(1000, 9999);
            if (orders.findByCode(code).isEmpty()) return code;
        }
        return "PM" + System.currentTimeMillis();
    }
}
