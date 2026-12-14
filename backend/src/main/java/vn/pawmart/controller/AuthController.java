package vn.pawmart.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.pawmart.dto.*;
import vn.pawmart.entity.AppUser;
import vn.pawmart.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal AppUser principal) {
        return UserDto.from(authService.require(principal));
    }

    @PutMapping("/me")
    public UserDto update(@AuthenticationPrincipal AppUser principal,
                          @Valid @RequestBody UpdateProfileRequest request) {
        return authService.updateProfile(principal, request);
    }
}
