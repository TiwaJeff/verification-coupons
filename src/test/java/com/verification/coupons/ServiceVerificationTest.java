package com.verification.coupons;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.verification.coupons.config.AppProperties;
import com.verification.coupons.model.Coupon;
import com.verification.coupons.model.DemandeVerification;
import com.verification.coupons.model.Devise;
import com.verification.coupons.model.Pays;
import com.verification.coupons.model.Resultat;
import com.verification.coupons.model.StatutVerification;
import com.verification.coupons.model.TypeRecharge;
import com.verification.coupons.repository.DemandeVerificationRepository;
import com.verification.coupons.repository.ResultatRepository;
import com.verification.coupons.service.EmailFournisseurService;
import com.verification.coupons.service.ServiceVerification;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;

@ExtendWith(MockitoExtension.class)
class ServiceVerificationTest {

    @Mock
    private DemandeVerificationRepository demandeRepository;

    @Mock
    private ResultatRepository resultatRepository;

    @Mock
    private EmailFournisseurService emailFournisseurService;

    private AppProperties appProperties;
    private ServiceVerification serviceVerification;

    @BeforeEach
    void setUp() {
        appProperties = new AppProperties();
        serviceVerification = new ServiceVerification(
                demandeRepository, resultatRepository, emailFournisseurService, appProperties);
    }

    @Test
    void verifierCoupon_savesAndReturnsPendingWhenEmailSucceeds() {
        DemandeVerification demande = buildValidDemande();
        when(demandeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(resultatRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Resultat resultat = serviceVerification.verifierCoupon(demande);

        assertThat(resultat.getValide()).isFalse();
        assertThat(resultat.getStatut()).isEqualTo(StatutVerification.EN_ATTENTE);
        assertThat(resultat.getValidationToken()).isNotBlank();
        assertThat(resultat.getMessage()).contains("patienter");
        verify(emailFournisseurService).envoyerDemandeVerification(eq(demande), anyString());
    }

    @Test
    void verifierCoupon_returnsFailureResultWhenEmailThrows() {
        DemandeVerification demande = buildValidDemande();
        when(demandeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(resultatRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new MailSendException("SMTP down"))
                .when(emailFournisseurService).envoyerDemandeVerification(any(), anyString());

        Resultat resultat = serviceVerification.verifierCoupon(demande);

        assertThat(resultat.getValide()).isFalse();
        assertThat(resultat.getStatut()).isEqualTo(StatutVerification.REFUSE);
        assertThat(resultat.getMessage()).contains("echoue");
    }

    @Test
    void confirmerParToken_validatesAndUpdatesResultat() {
        Resultat pending = new Resultat(false, StatutVerification.EN_ATTENTE, "En attente", "secret-token",
                buildValidDemande());
        when(resultatRepository.findByDemandeVerificationId(10L)).thenReturn(Optional.of(pending));
        when(resultatRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Resultat confirmed = serviceVerification.confirmerParToken(10L, "secret-token", true);
        assertThat(confirmed.getValide()).isTrue();
        assertThat(confirmed.getStatut()).isEqualTo(StatutVerification.VALIDE);

        assertThatThrownBy(() -> serviceVerification.confirmerParToken(10L, "wrong-token", true))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void crypterDonnees_formatsMontantAndCodesWhenCryptoDisabled() {
        DemandeVerification demande = buildValidDemande();
        String serialized = serviceVerification.crypterDonnees(demande.getCoupon());
        assertThat(serialized).isEqualTo("100.0|CODE-A|CODE-B");
    }

    @Test
    void crypterDonnees_encryptsWithAesGcmWhenCryptoEnabled() {
        byte[] rawKey = new byte[32];
        for (int i = 0; i < rawKey.length; i++) {
            rawKey[i] = (byte) i;
        }
        appProperties.getCrypto().setEnabled(true);
        appProperties.getCrypto().setSecretKey(Base64.getEncoder().encodeToString(rawKey));

        DemandeVerification demande = buildValidDemande();
        String encrypted = serviceVerification.crypterDonnees(demande.getCoupon());

        assertThat(encrypted).isNotBlank();
        assertThat(encrypted).doesNotContain("CODE-A");
    }

    @Test
    void mettreAJourResultat_updatesValideAndMessage() {
        Resultat existing = new Resultat(true, "En attente");
        when(resultatRepository.findByDemandeVerificationId(42L)).thenReturn(Optional.of(existing));
        when(resultatRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Resultat updated = serviceVerification.mettreAJourResultat(42L, false, "Coupon deja utilise");

        assertThat(updated.getValide()).isFalse();
        assertThat(updated.getMessage()).isEqualTo("Coupon deja utilise");
    }

    private DemandeVerification buildValidDemande() {
        Coupon coupon = new Coupon();
        coupon.setMontant(100.0f);
        coupon.setCode1("CODE-A");
        coupon.setCode2("CODE-B");
        coupon.setTypeRecharge(new TypeRecharge("PCS", "pcs"));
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
