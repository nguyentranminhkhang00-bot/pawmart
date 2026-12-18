package vn.pawmart.model;

/**
 * Một dòng trong giỏ hàng (chỉ nằm trong session, không lưu database).
 */
public class CartLine {

    private final Product product;
    private final int quantity;

    public CartLine(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getLineTotal() {
        return product.getEffectivePrice() * quantity;
    }
}
