package com.verification.coupons.repository;

import com.verification.coupons.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    boolean existsByTypeRechargeId(Long typeRechargeId);

    boolean existsByPaysId(Long paysId);
}
