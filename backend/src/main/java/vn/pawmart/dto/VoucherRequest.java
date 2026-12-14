package vn.pawmart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import vn.pawmart.entity.VoucherType;

import java.time.LocalDateTime;

public record VoucherRequest(
        @NotBlank(message = "Mã giảm giá không được để trống") String code,
        @NotBlank(message = "Tiêu đề không được để trống") String title,
        String description,
        VoucherType type,
        @Min(value = 0, message = "Giá trị giảm không hợp lệ") long value,
        long minOrder,
        Long maxDiscount,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Integer usageLimit,
        Boolean active
) {}
