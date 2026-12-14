package vn.pawmart.dto;

import jakarta.validation.constraints.NotBlank;
import vn.pawmart.entity.PetType;

public record CategoryRequest(
        @NotBlank(message = "Tên danh mục không được để trống") String name,
        String slug,
        PetType petType,
        String icon,
        String image,
        String description,
        Integer sortOrder
) {}
