package vn.pawmart.dto;

import jakarta.validation.constraints.NotBlank;
import vn.pawmart.entity.PostCategory;

public record PostRequest(
        @NotBlank(message = "Tiêu đề không được để trống") String title,
        String slug,
        String excerpt,
        String content,
        String image,
        String author,
        PostCategory category
) {}
