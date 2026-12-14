package vn.pawmart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ProductRequest(
        @NotBlank(message = "Tên sản phẩm không được để trống") String name,
        String slug,
        String sku,
        String shortDescription,
        String description,
        @Min(value = 0, message = "Giá không hợp lệ") long price,
        Long salePrice,
        @Min(value = 0, message = "Tồn kho không hợp lệ") int stock,
        String unit,
        String image,
        List<String> images,
        @NotNull(message = "Vui lòng chọn danh mục") Long categoryId,
        Long brandId,
        boolean featured,
        boolean active
) {}
