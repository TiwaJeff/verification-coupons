package com.verification.coupons.repository;

import com.verification.coupons.model.Devise;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviseRepository extends JpaRepository<Devise, Long> {
    Optional<Devise> findByCodeIgnoreCase(String code);
}
