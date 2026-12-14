package vn.pawmart.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.pawmart.dto.*;
import vn.pawmart.entity.AppUser;
import vn.pawmart.entity.Role;
import vn.pawmart.exception.ApiException;
import vn.pawmart.repository.UserRepository;
import vn.pawmart.security.JwtService;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email này đã được đăng ký");
        }
        AppUser user = new AppUser();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPhone(req.phone());
        user.setPasswordHash(encoder.encode(req.password()));
        user.setRole(Role.CUSTOMER);
        user.setPoints(0);
        users.save(user);
        return new AuthResponse(jwt.generateToken(user), UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        AppUser user = users.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng"));
        if (!user.isActive() || !encoder.matches(req.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng");
        }
        return new AuthResponse(jwt.generateToken(user), UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public AppUser require(AppUser principal) {
        if (principal == null) throw ApiException.unauthorized("Vui lòng đăng nhập để tiếp tục");
        return users.findById(principal.getId())
                .orElseThrow(() -> ApiException.unauthorized("Tài khoản không tồn tại"));
    }

    @Transactional
    public UserDto updateProfile(AppUser principal, UpdateProfileRequest req) {
        AppUser user = require(principal);
        user.setFullName(req.fullName().trim());
        user.setPhone(req.phone());
        return UserDto.from(users.save(user));
    }
}
