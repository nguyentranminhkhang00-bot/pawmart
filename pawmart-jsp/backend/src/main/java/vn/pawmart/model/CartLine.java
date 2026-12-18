package vn.pawmart.model;

/**
 * Một dòng trong giỏ hàng (chỉ nằm trong session, không lưu database).
 * Giá lấy theo biến thể (GoodVariants) chứ không theo sản phẩm cha.
 */
public class CartLine {

    private final Variant variant;
    private final Product product;
    private final int quantity;

    public CartLine(Variant variant, int quantity) {
        this(variant, null, quantity);
    }

    public CartLine(Variant variant, Product product, int quantity) {
        this.variant = variant;
        this.product = product;
        this.quantity = quantity;
    }

    public Variant getVariant() {
        return variant;
    }

    /** Có thể là null khi dòng được tạo chỉ từ Variant (đã join tên/ảnh sản phẩm cha). */
    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getLineTotal() {
        return variant.getPrice() * quantity;
    }
}
