package vn.pawmart.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.pawmart.dto.VoucherApplyRequest;
import vn.pawmart.dto.VoucherApplyResponse;
import vn.pawmart.entity.Voucher;
import vn.pawmart.entity.VoucherType;
import vn.pawmart.exception.ApiException;
import vn.pawmart.repository.VoucherRepository;

import java.util.List;

@Service
public class VoucherService {

    private final VoucherRepository vouchers;

    public VoucherService(VoucherRepository vouchers) {
        this.vouchers = vouchers;
    }

    @Transactional(readOnly = true)
    public List<Voucher> available() {
        return vouchers.findByActiveTrueOrderByMinOrderAsc().stream()
                .filter(Voucher::isAvailable)
                .toList();
    }

    @Transactional(readOnly = true)
    public VoucherApplyResponse apply(VoucherApplyRequest req) {
        DiscountResult result = validate(req.code(), req.subtotal());
        return new VoucherApplyResponse(
                result.voucher().getCode(),
                result.voucher().getTitle(),
                result.discount(),
                "Đã áp dụng mã " + result.voucher().getCode()
        );
    }

    @Transactional(readOnly = true)
    public DiscountResult validate(String code, long subtotal) {
        if (code == null || code.isBlank()) throw ApiException.badRequest("Vui lòng nhập mã giảm giá");
        Voucher voucher = vouchers.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> ApiException.badRequest("Mã giảm giá không tồn tại"));
        if (!voucher.isAvailable()) {
            throw ApiException.badRequest("Mã giảm giá đã hết hạn hoặc đã hết lượt sử dụng");
        }
        if (subtotal < voucher.getMinOrder()) {
            throw ApiException.badRequest("Đơn hàng tối thiểu " + money(voucher.getMinOrder()) + " mới dùng được mã này");
        }
        long discount = voucher.getType() == VoucherType.PERCENT
                ? subtotal * voucher.getValue() / 100
                : voucher.getValue();
        if (voucher.getMaxDiscount() != null) {
            discount = Math.min(discount, voucher.getMaxDiscount());
        }
        discount = Math.min(discount, subtotal);
        return new DiscountResult(voucher, discount);
    }

    @Transactional
    public void markUsed(Voucher voucher) {
        voucher.setUsedCount(voucher.getUsedCount() + 1);
        vouchers.save(voucher);
    }

    @Transactional(readOnly = true)
    public List<Voucher> listAll() {
        return vouchers.findAll();
    }

    @Transactional
    public Voucher save(vn.pawmart.dto.VoucherRequest req, Long id) {
        Voucher v = id == null ? new Voucher() : vouchers.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy mã giảm giá"));
        String code = req.code().trim().toUpperCase();
        if (id == null || !code.equalsIgnoreCase(v.getCode())) {
            vouchers.findByCodeIgnoreCase(code).ifPresent(other -> {
                if (!other.getId().equals(id)) throw ApiException.conflict("Mã giảm giá đã tồn tại");
            });
        }
        v.setCode(code);
        v.setTitle(req.title());
        v.setDescription(req.description());
        if (req.type() != null) v.setType(req.type());
        v.setValue(req.value());
        v.setMinOrder(req.minOrder());
        v.setMaxDiscount(req.maxDiscount());
        v.setStartAt(req.startAt());
        v.setEndAt(req.endAt());
        if (req.usageLimit() != null) v.setUsageLimit(req.usageLimit());
        if (req.active() != null) v.setActive(req.active());
        return vouchers.save(v);
    }

    @Transactional
    public void delete(Long id) {
        vouchers.delete(vouchers.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy mã giảm giá")));
    }

    private String money(long value) {
        return String.format("%,d", value).replace(',', '.') + "đ";
    }

    public record DiscountResult(Voucher voucher, long discount) {}
}
