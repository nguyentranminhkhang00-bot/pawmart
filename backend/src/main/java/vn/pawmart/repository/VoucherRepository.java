package vn.pawmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.pawmart.entity.Voucher;

import java.util.List;
import java.util.Optional;

public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    Optional<Voucher> findByCodeIgnoreCase(String code);

    List<Voucher> findByActiveTrueOrderByMinOrderAsc();

    boolean existsByCodeIgnoreCase(String code);
}
