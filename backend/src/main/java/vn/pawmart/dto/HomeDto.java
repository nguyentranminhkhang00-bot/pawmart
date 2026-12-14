package vn.pawmart.dto;

import vn.pawmart.entity.*;

import java.util.List;

public record HomeDto(
        List<Product> bestSellers,
        List<Product> newest,
        List<Category> categories,
        List<Brand> brands,
        List<Voucher> vouchers,
        List<BlogPost> posts,
        List<Store> stores
) {}
