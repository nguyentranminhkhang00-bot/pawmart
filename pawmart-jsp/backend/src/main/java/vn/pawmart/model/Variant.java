package vn.pawmart.model;

/**
 * Một biến thể sản phẩm (bảng GoodVariants): túi 1 kg, túi 3 kg, thùng...
 * Giá bán nằm ở đây, mỗi đơn hàng chọn từng biến thể cụ thể.
 */
public class Variant {

    private String id;
    private String goodId;
    private String sku;
    private String color;
    private String size;
    private String capacity;
    private int price;
    private boolean outOfStock;
    private boolean active;

    // Thông tin của sản phẩm cha (join từ Goods) để hiển thị trong giỏ/đơn hàng.
    private String goodName;
    private String goodImageUrl;
    private String goodDescription;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGoodId() {
        return goodId;
    }

    public void setGoodId(String goodId) {
        this.goodId = goodId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public boolean isOutOfStock() {
        return outOfStock;
    }

    public void setOutOfStock(boolean outOfStock) {
        this.outOfStock = outOfStock;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getGoodName() {
        return goodName;
    }

    public void setGoodName(String goodName) {
        this.goodName = goodName;
    }

    public String getGoodImageUrl() {
        return goodImageUrl;
    }

    public void setGoodImageUrl(String goodImageUrl) {
        this.goodImageUrl = goodImageUrl;
    }

    public String getGoodDescription() {
        return goodDescription;
    }

    public void setGoodDescription(String goodDescription) {
        this.goodDescription = goodDescription;
    }

    /** Nhãn mô tả biến thể: dòng đầu tiên không rỗng trong color/size/capacity/sku. */
    public String getSpecLabel() {
        if (capacity != null && !capacity.isBlank()) {
            return capacity.trim();
        }
        if (size != null && !size.isBlank()) {
            return size.trim();
        }
        if (color != null && !color.isBlank()) {
            return color.trim();
        }
        return (sku != null && !sku.isBlank()) ? sku.trim() : "";
    }
}
