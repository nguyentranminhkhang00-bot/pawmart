package vn.pawmart.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vn.pawmart.dto.*;
import vn.pawmart.entity.*;
import vn.pawmart.service.CatalogService;
import vn.pawmart.service.StatsService;
import vn.pawmart.service.VoucherService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminCatalogController {

    private final CatalogService catalogService;
    private final VoucherService voucherService;
    private final StatsService statsService;

    public AdminCatalogController(CatalogService catalogService, VoucherService voucherService,
                                  StatsService statsService) {
        this.catalogService = catalogService;
        this.voucherService = voucherService;
        this.statsService = statsService;
    }

    @GetMapping("/stats")
    public StatsDto stats() {
        return statsService.overview();
    }

    // ---------- Danh mục ----------

    @GetMapping("/categories")
    public List<Category> categories() {
        return catalogService.categories();
    }

    @PostMapping("/categories")
    public Category createCategory(@Valid @RequestBody CategoryRequest request) {
        return catalogService.saveCategory(request, null);
    }

    @PutMapping("/categories/{id}")
    public Category updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return catalogService.saveCategory(request, id);
    }

    @DeleteMapping("/categories/{id}")
    public void deleteCategory(@PathVariable Long id) {
        catalogService.deleteCategory(id);
    }

    // ---------- Thương hiệu ----------

    @GetMapping("/brands")
    public List<Brand> brands() {
        return catalogService.brands();
    }

    @PostMapping("/brands")
    public Brand createBrand(@Valid @RequestBody BrandRequest request) {
        return catalogService.saveBrand(request, null);
    }

    @PutMapping("/brands/{id}")
    public Brand updateBrand(@PathVariable Long id, @Valid @RequestBody BrandRequest request) {
        return catalogService.saveBrand(request, id);
    }

    @DeleteMapping("/brands/{id}")
    public void deleteBrand(@PathVariable Long id) {
        catalogService.deleteBrand(id);
    }

    // ---------- Bài viết ----------

    @GetMapping("/posts")
    public List<BlogPost> posts(@RequestParam(required = false) PostCategory category) {
        return catalogService.posts(category);
    }

    @PostMapping("/posts")
    public BlogPost createPost(@Valid @RequestBody PostRequest request) {
        return catalogService.savePost(request, null);
    }

    @PutMapping("/posts/{id}")
    public BlogPost updatePost(@PathVariable Long id, @Valid @RequestBody PostRequest request) {
        return catalogService.savePost(request, id);
    }

    @DeleteMapping("/posts/{id}")
    public void deletePost(@PathVariable Long id) {
        catalogService.deletePost(id);
    }

    // ---------- Mã giảm giá ----------

    @GetMapping("/vouchers")
    public List<Voucher> vouchers() {
        return voucherService.listAll();
    }

    @PostMapping("/vouchers")
    public Voucher createVoucher(@Valid @RequestBody VoucherRequest request) {
        return voucherService.save(request, null);
    }

    @PutMapping("/vouchers/{id}")
    public Voucher updateVoucher(@PathVariable Long id, @Valid @RequestBody VoucherRequest request) {
        return voucherService.save(request, id);
    }

    @DeleteMapping("/vouchers/{id}")
    public void deleteVoucher(@PathVariable Long id) {
        voucherService.delete(id);
    }
}
