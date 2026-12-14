package vn.pawmart.dto;

public record VoucherApplyResponse(
        String code,
        String title,
        long discount,
        String message
) {}
