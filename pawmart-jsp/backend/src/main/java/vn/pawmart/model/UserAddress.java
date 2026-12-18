package vn.pawmart.model;

/**
 * Một địa chỉ giao hàng đã lưu trong sổ địa chỉ của khách (bảng user_addresses).
 */
public class UserAddress {

    private int id;
    private int userId;
    private String receiverName;
    private String phone;
    private String address;
    private boolean defaultAddress;
    private String createdAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    /** EL đọc ${addr.defaultAddress} hoặc ${addr.default}. */
    public boolean isDefaultAddress() {
        return defaultAddress;
    }

    public boolean isDefault() {
        return defaultAddress;
    }

    public void setDefaultAddress(boolean defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
