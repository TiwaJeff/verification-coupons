package com.verification.coupons.repository;

import com.verification.coupons.model.Resultat;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultatRepository extends JpaRepository<Resultat, Long> {

    @EntityGraph(attributePaths = {
            "demandeVerification",
            "demandeVerification.coupon",
            "demandeVerification.coupon.typeRecharge",
            "demandeVerification.coupon.pays",
            "demandeVerification.coupon.devise"
    })
    Optional<Resultat> findByDemandeVerificationId(Long demandeId);

    @Override
    @EntityGraph(attributePaths = {
            "demandeVerification",
            "demandeVerification.coupon",
            "demandeVerification.coupon.typeRecharge",
            "demandeVerification.coupon.pays",
            "demandeVerification.coupon.devise"
    })
    Page<Resultat> findAll(Pageable pageable);
}
