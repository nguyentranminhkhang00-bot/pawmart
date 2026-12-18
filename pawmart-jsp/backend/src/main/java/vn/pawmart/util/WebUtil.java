package vn.pawmart.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Vài hàm dùng chung cho servlet.
 */
public final class WebUtil {

    private WebUtil() {
    }

    /** Đọc số nguyên từ request, sai hoặc thiếu thì trả về giá trị mặc định. */
    public static int parseInt(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Mã đơn hàng dạng PM20261214153045123 (PM + ngày giờ + mili giây). */
    public static String generateOrderCode() {
        return "PM" + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
    }

    /** Cắt chuỗi dài để hiển thị gọn (dùng cho mô tả sản phẩm trên card). */
    public static String shortText(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }
}
