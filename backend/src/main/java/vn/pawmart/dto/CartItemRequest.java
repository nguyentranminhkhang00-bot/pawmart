package vn.pawmart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
        @NotNull(message = "Thiếu mã sản phẩm") Long productId,
        @Min(value = 1, message = "Số lượng tối thiểu 1") int quantity
) {}
