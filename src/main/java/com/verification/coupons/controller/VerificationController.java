package com.verification.coupons.controller;

import com.verification.coupons.dto.ResultatResponse;
import com.verification.coupons.dto.UpdateResultatRequest;
import com.verification.coupons.dto.VerificationRequest;
import com.verification.coupons.dto.VerificationSummaryResponse;
import com.verification.coupons.model.Coupon;
import com.verification.coupons.model.DemandeVerification;
import com.verification.coupons.model.Resultat;
import com.verification.coupons.model.StatutVerification;
import com.verification.coupons.service.CaptchaService;
import com.verification.coupons.service.RateLimitService;
import com.verification.coupons.service.ReferentielService;
import com.verification.coupons.service.ServiceVerification;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/verifications")
@Tag(name = "Verifications", description = "Soumission et suivi des demandes de verification de coupons")
public class VerificationController {

    private final ServiceVerification serviceVerification;
    private final ReferentielService referentielService;
    private final CaptchaService captchaService;
    private final RateLimitService rateLimitService;

    public VerificationController(
            ServiceVerification serviceVerification,
            ReferentielService referentielService,
            CaptchaService captchaService,
            RateLimitService rateLimitService) {
        this.serviceVerification = serviceVerification;
        this.referentielService = referentielService;
        this.captchaService = captchaService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping
    @Operation(summary = "Soumettre une demande de verification de coupon")
    public ResponseEntity<ResultatResponse> soumettreVerification(
            @Valid @RequestBody VerificationRequest request,
            HttpServletRequest httpRequest) {

        String clientIp = extractClientIp(httpRequest);
        if (!rateLimitService.autoriserRequete(clientIp)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ResultatResponse(
                            null,
                            false,
                            StatutVerification.REFUSE,
                            "Trop de requetes. Veuillez patienter avant de reessayer.",
                            LocalDateTime.now()
                    ));
        }

        boolean captchaValide = captchaService.verifierCaptcha(request.captchaToken());

        Coupon coupon = new Coupon();
        coupon.setMontant(request.coupon().montant());
        coupon.setCode1(request.coupon().code1().trim());
        coupon.setCode2(trimToNull(request.coupon().code2()));
        coupon.setCode3(trimToNull(request.coupon().code3()));
        coupon.setCode4(trimToNull(request.coupon().code4()));
        coupon.setTypeRecharge(referentielService.getTypeRecharge(request.coupon().typeRechargeId()));
        coupon.setPays(referentielService.getPays(request.coupon().paysId()));
        coupon.setDevise(referentielService.getDevise(request.coupon().deviseId()));

        DemandeVerification demande = new DemandeVerification();
        demande.setEmail(request.email().trim());
        demande.setCaptchaValide(captchaValide);
        demande.setDateSoumission(LocalDateTime.now());
        demande.setCoupon(coupon);

        Resultat resultat = serviceVerification.verifierCoupon(demande);
        ResultatResponse response = ResultatResponse.from(resultat);

        if (resultat.getDemandeVerification() == null) {
            return ResponseEntity.badRequest().body(response);
        }
        if (resultat.getStatut() == StatutVerification.REFUSE) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Lister les demandes de verification (paginees, sans exposer les codes)")
    public Page<VerificationSummaryResponse> listerVerifications(
            @PageableDefault(size = 20, sort = "dateCreation", direction = Sort.Direction.DESC) Pageable pageable) {
        return serviceVerification.listerResultats(pageable)
                .map(VerificationSummaryResponse::from);
    }

    @GetMapping("/{demandeId}")
    @Operation(summary = "Consulter le resultat d'une demande par son identifiant")
    public ResultatResponse getResultat(@PathVariable Long demandeId) {
        return ResultatResponse.from(serviceVerification.getResultatParDemandeId(demandeId));
    }

    @PatchMapping("/{demandeId}/resultat")
    @Operation(summary = "Mettre a jour le resultat d'une demande apres retour fournisseur")
    public ResultatResponse mettreAJourResultat(
            @PathVariable Long demandeId,
            @Valid @RequestBody UpdateResultatRequest request) {
        Resultat updated = serviceVerification.mettreAJourResultat(
                demandeId,
                request.valide(),
                request.message()
        );
        return ResultatResponse.from(updated);
    }

    @GetMapping(value = "/{demandeId}/decision", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Confirmation par le fournisseur depuis le lien recu par email")
    public ResponseEntity<String> confirmerDecisionFournisseur(
            @PathVariable Long demandeId,
            @RequestParam String token,
            @RequestParam boolean valide) {
        try {
            Resultat updated = serviceVerification.confirmerParToken(demandeId, token, valide);
            boolean isOk = Boolean.TRUE.equals(updated.getValide());
            String title = isOk ? "Coupon confirme comme VALIDE" : "Coupon marque comme REFUSE";
            String accent = isOk ? "#15803d" : "#b91c1c";
            String badge = isOk ? "✓ VALIDE" : "✕ REFUSE";
            String html = """
                    <!doctype html>
                    <html lang="fr">
                    <head><meta charset="utf-8"><title>%s</title></head>
                    <body style="font-family:Arial,sans-serif;background:#0f172a;color:#f8fafc;display:flex;align-items:center;justify-content:center;min-height:100vh;margin:0;">
                      <div style="background:#1e293b;padding:32px;border-radius:14px;max-width:440px;text-align:center;box-shadow:0 20px 40px rgba(0,0,0,.4);">
                        <div style="display:inline-block;padding:8px 18px;border-radius:999px;background:%s;color:#fff;font-weight:700;margin-bottom:16px;">%s</div>
                        <h1 style="margin:0 0 12px;font-size:1.35rem;">Demande #%d</h1>
                        <p style="margin:0;color:#cbd5e1;line-height:1.5;">%s</p>
                      </div>
                    </body>
                    </html>
                    """.formatted(title, accent, badge, demandeId, updated.getMessage());
            return ResponseEntity.ok(html);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("<html><body><h2>Lien invalide ou expire.</h2></body></html>");
        }
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
