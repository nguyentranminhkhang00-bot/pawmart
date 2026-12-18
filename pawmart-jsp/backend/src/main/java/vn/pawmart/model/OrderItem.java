package vn.pawmart.model;

/**
 * Một dòng sản phẩm trong đơn hàng (bảng order_items).
 * Lưu lại tên và giá tại thời điểm mua để sau này sản phẩm đổi giá vẫn đúng.
 */
public class OrderItem {

    private int id;
    private int orderId;
    private int productId;
    private String productName;
    private int unitPrice;
    private int quantity;
    private String image;

    public int getLineTotal() {
        return unitPrice * quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(int unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
