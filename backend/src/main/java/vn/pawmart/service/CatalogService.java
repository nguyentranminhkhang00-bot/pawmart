package vn.pawmart.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.pawmart.dto.BrandRequest;
import vn.pawmart.dto.CategoryRequest;
import vn.pawmart.dto.PostRequest;
import vn.pawmart.entity.*;
import vn.pawmart.exception.ApiException;
import vn.pawmart.repository.*;
import vn.pawmart.util.Slugify;

import java.util.List;

@Service
public class CatalogService {

    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final StoreRepository stores;
    private final BlogPostRepository posts;
    private final ProductRepository products;

    public CatalogService(CategoryRepository categories, BrandRepository brands,
                          StoreRepository stores, BlogPostRepository posts, ProductRepository products) {
        this.categories = categories;
        this.brands = brands;
        this.stores = stores;
        this.posts = posts;
        this.products = products;
    }

    // ---------- Danh mục ----------

    @Transactional(readOnly = true)
    public List<Category> categories() {
        return categories.findAllByOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<Category> categoriesByPet(PetType petType) {
        return categories.findAllByOrderBySortOrderAsc().stream()
                .filter(c -> c.getPetType() == petType || c.getPetType() == PetType.ALL)
                .toList();
    }

    @Transactional(readOnly = true)
    public Category categoryBySlug(String slug) {
        return categories.findBySlug(slug).orElseThrow(() -> ApiException.notFound("Không tìm thấy danh mục"));
    }

    @Transactional
    public Category saveCategory(CategoryRequest req, Long id) {
        Category c = id == null ? new Category() : categories.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy danh mục"));
        c.setName(req.name().trim());
        String base = (req.slug() == null || req.slug().isBlank()) ? req.name() : req.slug();
        String slug = Slugify.slugify(base);
        if (id == null || !slug.equals(c.getSlug())) {
            c.setSlug(Slugify.uniqueSlug(slug, s -> categories.existsBySlug(s) && !s.equals(c.getSlug())));
        }
        if (req.petType() != null) c.setPetType(req.petType());
        c.setIcon(req.icon());
        c.setImage(req.image());
        c.setDescription(req.description());
        if (req.sortOrder() != null) c.setSortOrder(req.sortOrder());
        return categories.save(c);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category c = categories.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy danh mục"));
        long count = products.findAll((r, q, cb) -> cb.equal(r.get("category").get("id"), id)).size();
        if (count > 0) throw ApiException.badRequest("Danh mục còn " + count + " sản phẩm, không thể xoá");
        categories.delete(c);
    }

    // ---------- Thương hiệu ----------

    @Transactional(readOnly = true)
    public List<Brand> brands() {
        return brands.findAllByOrderByNameAsc();
    }

    @Transactional
    public Brand saveBrand(BrandRequest req, Long id) {
        Brand b = id == null ? new Brand() : brands.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy thương hiệu"));
        b.setName(req.name().trim());
        String base = (req.slug() == null || req.slug().isBlank()) ? req.name() : req.slug();
        String slug = Slugify.slugify(base);
        if (id == null || !slug.equals(b.getSlug())) {
            b.setSlug(Slugify.uniqueSlug(slug, s -> brands.existsBySlug(s) && !s.equals(b.getSlug())));
        }
        b.setLogo(req.logo());
        b.setOrigin(req.origin());
        b.setDescription(req.description());
        return brands.save(b);
    }

    @Transactional
    public void deleteBrand(Long id) {
        Brand b = brands.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy thương hiệu"));
        long count = products.findAll((r, q, cb) -> cb.equal(r.get("brand").get("id"), id)).size();
        if (count > 0) throw ApiException.badRequest("Thương hiệu còn " + count + " sản phẩm, không thể xoá");
        brands.delete(b);
    }

    // ---------- Cửa hàng ----------

    @Transactional(readOnly = true)
    public List<Store> stores() {
        return stores.findAllByOrderByCityAscNameAsc();
    }

    // ---------- Blog ----------

    @Transactional(readOnly = true)
    public List<BlogPost> posts(PostCategory category) {
        return category == null
                ? posts.findAllByOrderByPublishedAtDesc()
                : posts.findByCategoryOrderByPublishedAtDesc(category);
    }

    @Transactional(readOnly = true)
    public List<BlogPost> latestPosts() {
        return posts.findTop6ByOrderByPublishedAtDesc();
    }

    @Transactional
    public BlogPost postBySlug(String slug) {
        BlogPost post = posts.findBySlug(slug).orElseThrow(() -> ApiException.notFound("Không tìm thấy bài viết"));
        post.setViews(post.getViews() + 1);
        return posts.save(post);
    }

    @Transactional
    public BlogPost savePost(PostRequest req, Long id) {
        BlogPost p = id == null ? new BlogPost() : posts.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy bài viết"));
        p.setTitle(req.title().trim());
        String base = (req.slug() == null || req.slug().isBlank()) ? req.title() : req.slug();
        String slug = Slugify.slugify(base);
        if (id == null || !slug.equals(p.getSlug())) {
            p.setSlug(Slugify.uniqueSlug(slug, s -> posts.existsBySlug(s) && !s.equals(p.getSlug())));
        }
        p.setExcerpt(req.excerpt());
        p.setContent(req.content());
        p.setImage(req.image());
        if (req.author() != null && !req.author().isBlank()) p.setAuthor(req.author());
        if (req.category() != null) p.setCategory(req.category());
        return posts.save(p);
    }

    @Transactional
    public void deletePost(Long id) {
        posts.delete(posts.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy bài viết")));
    }
}
