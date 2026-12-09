package com.verification.coupons.repository;

import com.verification.coupons.model.Pays;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaysRepository extends JpaRepository<Pays, Long> {
    Optional<Pays> findByCodeIgnoreCase(String code);
}
