package com.verification.coupons.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Entity
@Table(name = "demandes_verification")
public class DemandeVerification {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*\\.[a-zA-Z]{2,}$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(name = "captcha_valide", nullable = false)
    private Boolean captchaValide = Boolean.FALSE;

    @Column(name = "date_soumission", nullable = false)
    private LocalDateTime dateSoumission;

    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "coupon_id", nullable = false)
    private Coupon coupon;

    public DemandeVerification() {
    }

    /**
     * Valide la coherence metier de la demande et du coupon associe.
     */
    public boolean valider() {
        String trimmedEmail = email == null ? "" : email.trim();
        if (trimmedEmail.length() > 254 || trimmedEmail.contains("..") || !EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            return false;
        }
        if (!Boolean.TRUE.equals(captchaValide)) {
            return false;
        }
        if (dateSoumission == null || coupon == null) {
            return false;
        }
        if (coupon.getMontant() == null || coupon.getMontant() <= 0f) {
            return false;
        }
        if (coupon.getCodesNonVides().isEmpty()) {
            return false;
        }
        return coupon.getTypeRecharge() != null
                && coupon.getPays() != null
                && coupon.getDevise() != null;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getCaptchaValide() {
        return captchaValide;
    }

    public void setCaptchaValide(Boolean captchaValide) {
        this.captchaValide = captchaValide;
    }

    public LocalDateTime getDateSoumission() {
        return dateSoumission;
    }

    public void setDateSoumission(LocalDateTime dateSoumission) {
        this.dateSoumission = dateSoumission;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public void setCoupon(Coupon coupon) {
        this.coupon = coupon;
    }
}
