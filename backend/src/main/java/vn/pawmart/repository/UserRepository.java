package vn.pawmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.pawmart.entity.AppUser;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRole(vn.pawmart.entity.Role role);
}
