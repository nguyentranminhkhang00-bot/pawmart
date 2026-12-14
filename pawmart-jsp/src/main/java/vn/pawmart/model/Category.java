package vn.pawmart.model;

/**
 * Một danh mục sản phẩm, ví dụ: "Hạt cho mèo".
 * Các trường trùng với cột trong bảng categories.
 */
public class Category {

    private int id;
    private String name;
    private String petType;   // CAT, DOG hoặc ALL
    private String icon;      // emoji hiển thị
    private int sortOrder;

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

    public String getPetType() {
        return petType;
    }

    public void setPetType(String petType) {
        this.petType = petType;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
