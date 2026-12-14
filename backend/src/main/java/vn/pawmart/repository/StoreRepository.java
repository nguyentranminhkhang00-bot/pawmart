package vn.pawmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.pawmart.entity.Store;

import java.util.List;

public interface StoreRepository extends JpaRepository<Store, Long> {

    List<Store> findAllByOrderByCityAscNameAsc();
}
