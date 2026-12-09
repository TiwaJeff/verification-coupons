package com.verification.coupons.service;

import com.verification.coupons.config.AppProperties;
import com.verification.coupons.exception.ResourceNotFoundException;
import com.verification.coupons.model.Coupon;
import com.verification.coupons.model.DemandeVerification;
import com.verification.coupons.model.Resultat;
import com.verification.coupons.model.StatutVerification;
import com.verification.coupons.repository.DemandeVerificationRepository;
import com.verification.coupons.repository.ResultatRepository;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.StringJoiner;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service principal de verification des coupons (correspond a
 * ServiceVerification du diagramme).
 */
@Service
public class ServiceVerification {

    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_BITS = 128;

    private final DemandeVerificationRepository demandeRepository;
    private final ResultatRepository resultatRepository;
    private final EmailFournisseurService emailFournisseurService;
    private final AppProperties appProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public ServiceVerification(
            DemandeVerificationRepository demandeRepository,
            ResultatRepository resultatRepository,
            EmailFournisseurService emailFournisseurService,
            AppProperties appProperties) {
        this.demandeRepository = demandeRepository;
        this.resultatRepository = resultatRepository;
        this.emailFournisseurService = emailFournisseurService;
        this.appProperties = appProperties;
    }

    /**
     * Valide la demande, enregistre la demande en base, transmet au fournisseur par
     * email
     * et retourne un Resultat en attente de validation par le fournisseur.
     */
    @Transactional
    public Resultat verifierCoupon(DemandeVerification demande) {
        if (demande == null) {
            return new Resultat(false, "La demande de verification est absente.");
        }

        if (demande.getDateSoumission() == null) {
            demande.setDateSoumission(LocalDateTime.now());
        }

        if (!demande.valider()) {
            return new Resultat(false, "Donnees de demande invalides ou CAPTCHA non valide.");
        }

        crypterDonnees(demande.getCoupon());

        DemandeVerification savedDemande = demandeRepository.save(demande);
        String validationToken = UUID.randomUUID().toString();

        try {
            emailFournisseurService.envoyerDemandeVerification(savedDemande, validationToken);
            Resultat resultat = new Resultat(
                    false,
                    StatutVerification.EN_ATTENTE,
                    "Votre coupon est en cours de verification. Veuillez patienter quelques minutes.",
                    validationToken,
                    savedDemande);
            return resultatRepository.save(resultat);
        } catch (MailException ex) {
            Resultat resultat = new Resultat(
                    false,
                    StatutVerification.REFUSE,
                    "La demande a ete enregistree mais l'envoi par email au fournisseur a echoue.",
                    null,
                    savedDemande);
            return resultatRepository.save(resultat);
        }
    }

    /**
     * Serialise les donnees du coupon. Si app.crypto.enabled=true, chiffre en
     * AES-256-GCM.
     */
    public String crypterDonnees(Coupon coupon) {
        if (coupon == null) {
            return "";
        }
        StringJoiner joiner = new StringJoiner("|");
        joiner.add(String.valueOf(coupon.getMontant()));
        coupon.getCodesNonVides().forEach(joiner::add);
        String payload = joiner.toString();

        if (!appProperties.getCrypto().isEnabled()) {
            return payload;
        }

        byte[] keyBytes = Base64.getDecoder().decode(appProperties.getCrypto().getSecretKey());
        if (keyBytes.length != 32) {
            throw new IllegalStateException("app.crypto.secret-key doit etre une cle Base64 de 32 octets (AES-256).");
        }

        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            SecretKey secretKey = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            ByteBuffer buffer = ByteBuffer.allocate(iv.length + encrypted.length);
            buffer.put(iv);
            buffer.put(encrypted);
            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Impossible de chiffrer les donnees du coupon.", ex);
        }
    }

    @Transactional(readOnly = true)
    public Page<Resultat> listerResultats(Pageable pageable) {
        return resultatRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Resultat getResultatParDemandeId(Long demandeId) {
        return resultatRepository.findByDemandeVerificationId(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun resultat trouve pour la demande #" + demandeId));
    }

    @Transactional
    public Resultat mettreAJourResultat(Long demandeId, boolean valide, String message) {
        Resultat resultat = getResultatParDemandeId(demandeId);
        resultat.setValide(valide);
        resultat.setStatut(valide ? StatutVerification.VALIDE : StatutVerification.REFUSE);
        resultat.setMessage(message.trim());
        return resultatRepository.save(resultat);
    }

    @Transactional
    public Resultat confirmerParToken(Long demandeId, String token, boolean valide) {
        Resultat resultat = getResultatParDemandeId(demandeId);
        String expectedToken = resultat.getValidationToken();
        if (expectedToken == null || token == null
                || !MessageDigest.isEqual(
                        expectedToken.getBytes(StandardCharsets.UTF_8),
                        token.getBytes(StandardCharsets.UTF_8))) {
            throw new IllegalArgumentException("Jeton de validation invalide ou expire.");
        }

        resultat.setValide(valide);
        resultat.setStatut(valide ? StatutVerification.VALIDE : StatutVerification.REFUSE);
        resultat.setMessage(valide
                ? "Coupon valide !"
                : "Coupon invalide ou refuse.");
        return resultatRepository.save(resultat);
    }
}
