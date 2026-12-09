package com.verification.coupons.repository;

import com.verification.coupons.model.DemandeVerification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandeVerificationRepository extends JpaRepository<DemandeVerification, Long> {
}
