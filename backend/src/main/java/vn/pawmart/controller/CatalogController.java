package vn.pawmart.controller;

import org.springframework.web.bind.annotation.*;
import vn.pawmart.entity.*;
import vn.pawmart.service.CatalogService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public List<Category> categories(@RequestParam(required = false) PetType petType) {
        return petType == null ? catalogService.categories() : catalogService.categoriesByPet(petType);
    }

    @GetMapping("/categories/{slug}")
    public Category category(@PathVariable String slug) {
        return catalogService.categoryBySlug(slug);
    }

    @GetMapping("/brands")
    public List<Brand> brands() {
        return catalogService.brands();
    }

    @GetMapping("/stores")
    public List<Store> stores() {
        return catalogService.stores();
    }

    @GetMapping("/posts")
    public List<BlogPost> posts(@RequestParam(required = false) PostCategory category) {
        return catalogService.posts(category);
    }

    @GetMapping("/posts/{slug}")
    public BlogPost post(@PathVariable String slug) {
        return catalogService.postBySlug(slug);
    }
}
