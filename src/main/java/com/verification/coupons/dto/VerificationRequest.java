package com.verification.coupons.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record VerificationRequest(
        @NotBlank(message = "L'email est obligatoire.")
        @Size(max = 254, message = "L'email ne doit pas depasser 254 caracteres.")
        @Email(message = "Le format de l'email est invalide.")
        @Pattern(
                regexp = "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*\\.[a-zA-Z]{2,}$",
                message = "Le format de l'email doit respecter la norme des adresses email (ex: nom@domaine.com)."
        )
        String email,

        String captchaToken,

        @NotNull(message = "Les informations du coupon sont obligatoires.")
        @Valid
        CouponRequest coupon
) {
    public record CouponRequest(
            @NotNull(message = "Le montant est obligatoire.")
            @Positive(message = "Le montant doit etre strictement positif.")
            Float montant,

            @NotBlank(message = "Au moins le premier code (code1) est obligatoire.")
            String code1,

            String code2,
            String code3,
            String code4,

            @NotNull(message = "Le type de recharge est obligatoire.")
            Long typeRechargeId,

            @NotNull(message = "Le pays est obligatoire.")
            Long paysId,

            @NotNull(message = "La devise est obligatoire.")
            Long deviseId
    ) {
    }
}
