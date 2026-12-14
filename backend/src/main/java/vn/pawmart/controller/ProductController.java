package vn.pawmart.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.pawmart.dto.PageResponse;
import vn.pawmart.dto.ReviewRequest;
import vn.pawmart.entity.AppUser;
import vn.pawmart.entity.PetType;
import vn.pawmart.entity.Product;
import vn.pawmart.entity.Review;
import vn.pawmart.exception.ApiException;
import vn.pawmart.service.AuthService;
import vn.pawmart.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final AuthService authService;

    public ProductController(ProductService productService, AuthService authService) {
        this.productService = productService;
        this.authService = authService;
    }

    @GetMapping
    public PageResponse<Product> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) PetType petType,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(defaultValue = "default") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Page<Product> result = productService.search(q, category, brand, petType,
                minPrice, maxPrice, featured, false, sort, page, size);
        return PageResponse.of(result, p -> p);
    }

    @GetMapping("/{slug}")
    public Product detail(@PathVariable String slug) {
        return productService.bySlug(slug);
    }

    @GetMapping("/{slug}/related")
    public List<Product> related(@PathVariable String slug,
                                 @RequestParam(defaultValue = "6") int limit) {
        Product product = productService.bySlug(slug);
        return productService.related(product, Math.min(Math.max(limit, 1), 12));
    }

    @GetMapping("/{id}/reviews")
    public List<Review> reviews(@PathVariable Long id) {
        return productService.reviews(id);
    }

    @PostMapping("/{id}/reviews")
    public Review addReview(@AuthenticationPrincipal AppUser principal,
                            @PathVariable Long id,
                            @Valid @RequestBody ReviewRequest request) {
        AppUser user = authService.require(principal);
        if (principal == null) throw ApiException.unauthorized("Vui lòng đăng nhập để đánh giá");
        return productService.addReview(user, id, request);
    }
}
