package vn.pawmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.pawmart.entity.Address;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserIdOrderByDefaultAddressDescIdDesc(Long userId);

    Optional<Address> findFirstByUserIdAndDefaultAddressTrue(Long userId);
}
