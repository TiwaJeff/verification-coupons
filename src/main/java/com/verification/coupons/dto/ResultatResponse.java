package com.verification.coupons.dto;

import com.verification.coupons.model.Resultat;
import com.verification.coupons.model.StatutVerification;
import java.time.LocalDateTime;

public record ResultatResponse(
        Long demandeId,
        boolean valide,
        StatutVerification statut,
        String message,
        LocalDateTime dateCreation
) {
    public static ResultatResponse from(Resultat resultat) {
        Long demandeId = resultat.getDemandeVerification() != null
                ? resultat.getDemandeVerification().getId()
                : null;
        return new ResultatResponse(
                demandeId,
                Boolean.TRUE.equals(resultat.getValide()),
                resultat.getStatut(),
                resultat.getMessage(),
                resultat.getDateCreation()
        );
    }
}
