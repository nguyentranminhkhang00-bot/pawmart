package vn.pawmart.model;

import java.sql.Timestamp;

/**
 * Một sản phẩm trong bảng products.
 * JSP đọc dữ liệu qua các hàm get... (ví dụ ${product.name}).
 */
public class Product {

    private int id;
    private String name;
    private String description;
    private int price;          // giá gốc (VND)
    private Integer salePrice;  // giá khuyến mãi, null nếu không giảm
    private int stock;
    private String image;
    private String brand;
    private String petType;     // CAT, DOG, ALL
    private int categoryId;
    private String categoryName; // lấy thêm từ bảng categories khi JOIN
    private boolean featured;
    private boolean active;
    private boolean deleted;     // xoá mềm: ẩn khỏi cửa hàng nhưng vẫn giữ lịch sử đơn hàng
    private int soldCount;
    private Timestamp createdAt;

    /** Giá thực tế khách phải trả: có khuyến mãi thì lấy salePrice. */
    public int getEffectivePrice() {
        return salePrice != null && salePrice > 0 ? salePrice : price;
    }

    /** Phần trăm giảm giá để hiện badge "GIẢM 12%". */
    public int getDiscountPercent() {
        if (salePrice == null || salePrice <= 0 || salePrice >= price) {
            return 0;
        }
        return (int) Math.round((price - salePrice) * 100.0 / price);
    }

    public boolean isOnSale() {
        return salePrice != null && salePrice > 0 && salePrice < price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public Integer getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(Integer salePrice) {
        this.salePrice = salePrice;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getPetType() {
        return petType;
    }

    public void setPetType(String petType) {
        this.petType = petType;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public int getSoldCount() {
        return soldCount;
    }

    public void setSoldCount(int soldCount) {
        this.soldCount = soldCount;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
