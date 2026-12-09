package com.verification.coupons.repository;

import com.verification.coupons.model.TypeRecharge;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TypeRechargeRepository extends JpaRepository<TypeRecharge, Long> {
    Optional<TypeRecharge> findByLibelleIgnoreCase(String libelle);
}
