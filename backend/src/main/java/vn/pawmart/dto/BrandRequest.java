package vn.pawmart.dto;

import jakarta.validation.constraints.NotBlank;

public record BrandRequest(
        @NotBlank(message = "Tên thương hiệu không được để trống") String name,
        String slug,
        String logo,
        String origin,
        String description
) {}
