package vn.pawmart.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Băm và kiểm tra mật khẩu bằng BCrypt.
 *
 * Vì sao không lưu mật khẩu thô? Nếu database bị lộ, kẻ xấu đọc được mật khẩu
 * của khách. BCrypt là hàm một chiều: chỉ so sánh được, không dịch ngược.
 */
public class PasswordUtil {

    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    public static boolean matches(String rawPassword, String hashed) {
        if (rawPassword == null || hashed == null) {
            return false;
        }
        return BCrypt.checkpw(rawPassword, hashed);
    }
}
