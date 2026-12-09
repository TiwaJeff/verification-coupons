package com.verification.coupons.dto;

import com.verification.coupons.model.Coupon;
import com.verification.coupons.model.DemandeVerification;
import com.verification.coupons.model.Resultat;
import com.verification.coupons.model.StatutVerification;
import java.time.LocalDateTime;

public record VerificationSummaryResponse(
        Long demandeId,
        String email,
        String typeRecharge,
        String pays,
        String devise,
        Float montant,
        int nombreCodes,
        boolean valide,
        StatutVerification statut,
        String message,
        LocalDateTime dateSoumission,
        LocalDateTime dateResultat
) {
    public static VerificationSummaryResponse from(Resultat resultat) {
        DemandeVerification demande = resultat.getDemandeVerification();
        Coupon coupon = demande.getCoupon();
        return new VerificationSummaryResponse(
                demande.getId(),
                demande.getEmail(),
                coupon.getTypeRecharge().getLibelle(),
                coupon.getPays().getCode(),
                coupon.getDevise().getCode(),
                coupon.getMontant(),
                coupon.getCodesNonVides().size(),
                Boolean.TRUE.equals(resultat.getValide()),
                resultat.getStatut(),
                resultat.getMessage(),
                demande.getDateSoumission(),
                resultat.getDateCreation()
        );
    }
}
