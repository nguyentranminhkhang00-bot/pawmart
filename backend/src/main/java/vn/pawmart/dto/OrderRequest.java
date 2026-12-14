package vn.pawmart.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import vn.pawmart.entity.PaymentMethod;

import java.util.List;

public record OrderRequest(
        @NotBlank(message = "Vui lòng nhập tên người nhận") String receiverName,
        @NotBlank(message = "Vui lòng nhập số điện thoại")
        @Pattern(regexp = "^(0|\\+84)[0-9]{8,10}$", message = "Số điện thoại không hợp lệ") String phone,
        @NotBlank(message = "Vui lòng nhập địa chỉ giao hàng") String address,
        String note,
        PaymentMethod paymentMethod,
        String voucherCode,
        @NotEmpty(message = "Giỏ hàng đang trống") @Valid List<CartItemRequest> items
) {}
