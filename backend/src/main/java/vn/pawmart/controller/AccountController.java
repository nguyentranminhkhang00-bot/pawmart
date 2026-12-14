package vn.pawmart.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.pawmart.dto.AddressRequest;
import vn.pawmart.entity.Address;
import vn.pawmart.entity.AppUser;
import vn.pawmart.service.AccountService;
import vn.pawmart.service.AuthService;

import java.util.List;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;
    private final AuthService authService;

    public AccountController(AccountService accountService, AuthService authService) {
        this.accountService = accountService;
        this.authService = authService;
    }

    @GetMapping("/addresses")
    public List<Address> addresses(@AuthenticationPrincipal AppUser principal) {
        return accountService.addresses(authService.require(principal));
    }

    @PostMapping("/addresses")
    public Address add(@AuthenticationPrincipal AppUser principal,
                       @Valid @RequestBody AddressRequest request) {
        return accountService.addAddress(authService.require(principal), request);
    }

    @DeleteMapping("/addresses/{id}")
    public void delete(@AuthenticationPrincipal AppUser principal, @PathVariable Long id) {
        accountService.deleteAddress(authService.require(principal), id);
    }
}
