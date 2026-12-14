package vn.pawmart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record VoucherApplyRequest(
        @NotBlank(message = "Vui lòng nhập mã giảm giá") String code,
        @Min(value = 0, message = "Tạm tính không hợp lệ") long subtotal
) {}
