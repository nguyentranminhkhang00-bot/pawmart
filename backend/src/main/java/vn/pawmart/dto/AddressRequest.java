package vn.pawmart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddressRequest(
        @NotBlank(message = "Vui lòng nhập tên người nhận") String receiverName,
        @NotBlank(message = "Vui lòng nhập số điện thoại")
        @Pattern(regexp = "^(0|\\+84)[0-9]{8,10}$", message = "Số điện thoại không hợp lệ") String phone,
        @NotBlank(message = "Vui lòng nhập địa chỉ") String line,
        String ward,
        String district,
        @NotBlank(message = "Vui lòng nhập tỉnh/thành") String city,
        boolean defaultAddress
) {}
