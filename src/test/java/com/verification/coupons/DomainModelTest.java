package com.verification.coupons;

import static org.assertj.core.api.Assertions.assertThat;

import com.verification.coupons.model.Coupon;
import com.verification.coupons.model.DemandeVerification;
import com.verification.coupons.model.Devise;
import com.verification.coupons.model.Pays;
import com.verification.coupons.model.TypeRecharge;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class DomainModelTest {

    @Test
    void getCodesNonVides_ignoresNullAndBlankCodes() {
        Coupon coupon = new Coupon();
        coupon.setCode1("  CODE-1  ");
        coupon.setCode2("");
        coupon.setCode3(null);
        coupon.setCode4("CODE-4");

        assertThat(coupon.getCodesNonVides()).containsExactly("CODE-1", "CODE-4");
    }

    @Test
    void valider_returnsTrueWhenAllFieldsValid() {
        DemandeVerification demande = buildValidDemande();
        assertThat(demande.valider()).isTrue();
    }

    @Test
    void valider_returnsFalseWhenEmailInvalidOrCaptchaFalse() {
        DemandeVerification invalidEmail = buildValidDemande();
        invalidEmail.setEmail("email-invalide");
        assertThat(invalidEmail.valider()).isFalse();

        DemandeVerification invalidCaptcha = buildValidDemande();
        invalidCaptcha.setCaptchaValide(false);
        assertThat(invalidCaptcha.valider()).isFalse();
    }

    @Test
    void valider_returnsFalseWhenMontantInvalidOrNoCodes() {
        DemandeVerification zeroAmount = buildValidDemande();
        zeroAmount.getCoupon().setMontant(0f);
        assertThat(zeroAmount.valider()).isFalse();

        DemandeVerification emptyCodes = buildValidDemande();
        emptyCodes.getCoupon().setCode1("   ");
        assertThat(emptyCodes.valider()).isFalse();
    }

    private DemandeVerification buildValidDemande() {
        Coupon coupon = new Coupon();
        coupon.setMontant(50.0f);
        coupon.setCode1("1234-5678-9012");
        coupon.setTypeRecharge(new TypeRecharge("Transcash", "transcash"));
        coupon.setPays(new Pays("FR", "France"));
        coupon.setDevise(new Devise("EUR", "€"));

        DemandeVerification demande = new DemandeVerification();
        demande.setEmail("client@example.com");
        demande.setCaptchaValide(true);
        demande.setDateSoumission(LocalDateTime.now());
        demande.setCoupon(coupon);
        return demande;
    }
}
