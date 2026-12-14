package vn.pawmart.controller;

import org.springframework.web.bind.annotation.*;
import vn.pawmart.dto.HomeDto;
import vn.pawmart.service.CatalogService;
import vn.pawmart.service.ProductService;
import vn.pawmart.service.VoucherService;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final ProductService productService;
    private final CatalogService catalogService;
    private final VoucherService voucherService;

    public HomeController(ProductService productService, CatalogService catalogService,
                          VoucherService voucherService) {
        this.productService = productService;
        this.catalogService = catalogService;
        this.voucherService = voucherService;
    }

    @GetMapping
    public HomeDto home() {
        return new HomeDto(
                productService.bestSellers(8),
                productService.newest(8),
                catalogService.categories(),
                catalogService.brands(),
                voucherService.available(),
                catalogService.latestPosts(),
                catalogService.stores()
        );
    }
}
