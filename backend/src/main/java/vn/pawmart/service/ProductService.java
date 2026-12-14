package vn.pawmart.service;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.pawmart.dto.ProductRequest;
import vn.pawmart.dto.ReviewRequest;
import vn.pawmart.entity.*;
import vn.pawmart.exception.ApiException;
import vn.pawmart.repository.*;
import vn.pawmart.util.Slugify;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ReviewRepository reviews;

    public ProductService(ProductRepository products, CategoryRepository categories,
                          BrandRepository brands, ReviewRepository reviews) {
        this.products = products;
        this.categories = categories;
        this.brands = brands;
        this.reviews = reviews;
    }

    @Transactional(readOnly = true)
    public Page<Product> search(String q, String category, String brand, PetType petType,
                                Long minPrice, Long maxPrice, Boolean featured,
                                boolean includeInactive, String sort, int page, int size) {
        Specification<Product> spec = buildSpec(q, category, brand, petType, minPrice, maxPrice, featured, includeInactive);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 60), sortOf(sort));
        return products.findAll(spec, pageable);
    }

    private Specification<Product> buildSpec(String q, String category, String brand, PetType petType,
                                             Long minPrice, Long maxPrice, Boolean featured, boolean includeInactive) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (!includeInactive) ps.add(cb.isTrue(root.get("active")));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("shortDescription")), like)
                ));
            }
            if (category != null && !category.isBlank()) {
                ps.add(cb.equal(root.join("category").get("slug"), category));
            }
            if (brand != null && !brand.isBlank()) {
                ps.add(cb.equal(root.join("brand").get("slug"), brand));
            }
            if (petType != null) {
                ps.add(root.join("category").get("petType").in(petType, PetType.ALL));
            }
            if (minPrice != null) ps.add(cb.greaterThanOrEqualTo(root.get("effectivePrice"), minPrice));
            if (maxPrice != null) ps.add(cb.lessThanOrEqualTo(root.get("effectivePrice"), maxPrice));
            if (featured != null) ps.add(cb.equal(root.get("featured"), featured));
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    private Sort sortOf(String sort) {
        if (sort == null) sort = "default";
        return switch (sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "effectivePrice");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "effectivePrice");
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "rating" -> Sort.by(Sort.Direction.DESC, "rating");
            case "best_selling" -> Sort.by(Sort.Direction.DESC, "soldCount");
            default -> Sort.by(Sort.Direction.DESC, "featured").and(Sort.by(Sort.Direction.DESC, "soldCount"));
        };
    }

    @Transactional(readOnly = true)
    public Product bySlug(String slug) {
        return products.findBySlug(slug).orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));
    }

    @Transactional(readOnly = true)
    public Product byId(Long id) {
        return products.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));
    }

    @Transactional(readOnly = true)
    public List<Product> related(Product product, int limit) {
        return products.findAll((root, query, cb) -> cb.and(
                        cb.isTrue(root.get("active")),
                        cb.equal(root.join("category").get("id"), product.getCategory().getId()),
                        cb.notEqual(root.get("id"), product.getId())
                ), PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "soldCount")))
                .getContent();
    }

    @Transactional(readOnly = true)
    public List<Product> bestSellers(int limit) {
        return products.findAll((r, q, cb) -> cb.isTrue(r.get("active")),
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "soldCount"))).getContent();
    }

    @Transactional(readOnly = true)
    public List<Product> newest(int limit) {
        return products.findAll((r, q, cb) -> cb.isTrue(r.get("active")),
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
    }

    // ---------- Đánh giá ----------

    @Transactional(readOnly = true)
    public List<Review> reviews(Long productId) {
        return reviews.findByProductIdOrderByCreatedAtDesc(productId);
    }

    @Transactional
    public Review addReview(AppUser user, Long productId, ReviewRequest req) {
        Product product = byId(productId);
        Review review = new Review();
        review.setProduct(product);
        review.setUser(user);
        review.setAuthorName(maskName(user.getFullName()));
        review.setRating(req.rating());
        review.setComment(req.comment());
        reviews.save(review);

        product.setReviewCount((int) reviews.countByProductId(productId));
        product.setRating(Math.round(reviews.averageRating(productId) * 10.0) / 10.0);
        products.save(product);
        return review;
    }

    private String maskName(String name) {
        if (name == null || name.isBlank()) return "Khách hàng";
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder(parts[parts.length - 1]);
        if (parts.length > 1) {
            sb.append(" ").append(parts[0].charAt(0)).append(".");
        }
        return sb.toString();
    }

    // ---------- Admin CRUD ----------

    @Transactional
    public Product create(ProductRequest req) {
        Product p = new Product();
        apply(p, req, true);
        return products.save(p);
    }

    @Transactional
    public Product update(Long id, ProductRequest req) {
        Product p = byId(id);
        apply(p, req, false);
        return products.save(p);
    }

    @Transactional
    public void delete(Long id) {
        Product p = byId(id);
        p.setActive(false);
        products.save(p);
    }

    private void apply(Product p, ProductRequest req, boolean creating) {
        p.setName(req.name().trim());
        String desired = (req.slug() == null || req.slug().isBlank()) ? req.name() : req.slug();
        String slug = Slugify.slugify(desired);
        if (creating || !slug.equals(p.getSlug())) {
            p.setSlug(Slugify.uniqueSlug(slug, s -> products.existsBySlug(s) && !s.equals(p.getSlug())));
        }
        p.setSku(req.sku());
        p.setShortDescription(req.shortDescription());
        p.setDescription(req.description());
        p.setPrice(req.price());
        p.setSalePrice(req.salePrice() != null && req.salePrice() > 0 ? req.salePrice() : null);
        p.setStock(req.stock());
        p.setUnit(req.unit());
        p.setImage(req.image());
        p.setFeatured(req.featured());
        p.setActive(req.active());
        if (req.images() != null) {
            p.getImages().clear();
            p.getImages().addAll(req.images().stream().filter(s -> s != null && !s.isBlank()).toList());
        }
        Category category = categories.findById(req.categoryId())
                .orElseThrow(() -> ApiException.badRequest("Danh mục không tồn tại"));
        p.setCategory(category);
        if (req.brandId() != null) {
            p.setBrand(brands.findById(req.brandId())
                    .orElseThrow(() -> ApiException.badRequest("Thương hiệu không tồn tại")));
        } else {
            p.setBrand(null);
        }
    }
}
