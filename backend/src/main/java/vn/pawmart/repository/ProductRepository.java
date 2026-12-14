package vn.pawmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.pawmart.entity.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Product> findTop8ByActiveTrueOrderBySoldCountDesc();

    List<Product> findByFeaturedTrueAndActiveTrueOrderBySoldCountDesc();

    long countByActiveTrue();
}
