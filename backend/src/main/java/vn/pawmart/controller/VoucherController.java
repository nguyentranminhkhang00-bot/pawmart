package vn.pawmart.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vn.pawmart.dto.VoucherApplyRequest;
import vn.pawmart.dto.VoucherApplyResponse;
import vn.pawmart.entity.Voucher;
import vn.pawmart.service.VoucherService;

import java.util.List;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @GetMapping
    public List<Voucher> available() {
        return voucherService.available();
    }

    @PostMapping("/apply")
    public VoucherApplyResponse apply(@Valid @RequestBody VoucherApplyRequest request) {
        return voucherService.apply(request);
    }
}
