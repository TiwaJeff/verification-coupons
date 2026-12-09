package com.verification.coupons.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateResultatRequest(
        @NotNull(message = "Le statut 'valide' est obligatoire.")
        Boolean valide,

        @NotBlank(message = "Le message de resultat est obligatoire.")
        String message
) {
}
