package vn.pawmart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @Min(value = 1, message = "Đánh giá từ 1 đến 5 sao")
        @Max(value = 5, message = "Đánh giá từ 1 đến 5 sao") int rating,
        @NotBlank(message = "Vui lòng nhập nội dung đánh giá")
        @Size(max = 1000, message = "Nội dung tối đa 1000 ký tự") String comment
) {}
