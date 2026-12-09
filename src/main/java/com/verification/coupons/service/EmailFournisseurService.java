package com.verification.coupons.service;

import com.verification.coupons.config.AppProperties;
import com.verification.coupons.model.Coupon;
import com.verification.coupons.model.DemandeVerification;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

/**
 * Service responsable de l'envoi des demandes de verification au fournisseur
 * par email.
 */
@Service
public class EmailFournisseurService {

    private static final Logger log = LoggerFactory.getLogger(EmailFournisseurService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AppProperties appProperties;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String smtpUsername;

    public EmailFournisseurService(
            AppProperties appProperties,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${spring.mail.username:}") String smtpUsername) {
        this.appProperties = appProperties;
        this.mailSenderProvider = mailSenderProvider;
        this.smtpUsername = smtpUsername == null ? "" : smtpUsername.trim();
    }

    public void envoyerDemandeVerification(DemandeVerification demande) {
        envoyerDemandeVerification(demande, null);
    }

    public void envoyerDemandeVerification(DemandeVerification demande, String validationToken) {
        Coupon coupon = demande.getCoupon();
        String sujet = String.format(
                "[Verification #%d] %s - %.2f %s (%s)",
                demande.getId(),
                coupon.getTypeRecharge().getLibelle(),
                coupon.getMontant(),
                coupon.getDevise().getCode(),
                coupon.getPays().getCode());

        String textBody = construireCorpsEmail(demande, validationToken);
        String htmlBody = construireCorpsHtml(demande, validationToken);

        if (!appProperties.getMail().isEnabled()) {
            log.info(
                    "Mode simulation email (app.mail.enabled=false) : destinataire={}, sujet='{}', nbCodes={}",
                    appProperties.getMail().getSupplierEmail(),
                    sujet,
                    coupon.getCodesNonVides().size());
            if (validationToken != null && !validationToken.isBlank()) {
                log.info("Lien validation fournisseur (#{}) : {}", demande.getId(),
                        buildDecisionUrl(demande.getId(), validationToken, true));
                log.info("Lien refus fournisseur (#{}) : {}", demande.getId(),
                        buildDecisionUrl(demande.getId(), validationToken, false));
            }
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new MailSendException("JavaMailSender indisponible alors que app.mail.enabled=true.");
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
            helper.setFrom(resolveSenderAddress());
            helper.setTo(appProperties.getMail().getSupplierEmail());
            helper.setReplyTo(demande.getEmail());
            helper.setSubject(sujet);
            helper.setText(textBody, htmlBody);

            mailSender.send(mimeMessage);
            log.info("Email de verification envoye a {} pour la demande #{}",
                    appProperties.getMail().getSupplierEmail(), demande.getId());
        } catch (MessagingException ex) {
            throw new MailPreparationException("Impossible de preparer l'email de verification.", ex);
        } catch (MailException ex) {
            log.error("Echec d'envoi email pour la demande #{}: {}", demande.getId(), ex.getMessage());
            throw ex;
        }
    }

    private String construireCorpsEmail(DemandeVerification demande, String validationToken) {
        Coupon coupon = demande.getCoupon();
        StringBuilder sb = new StringBuilder();
        sb.append("Nouvelle demande de verification de coupon (#").append(demande.getId()).append(")\n");
        sb.append("---------------------------------------------------\n");
        sb.append("Reference demande : #").append(demande.getId()).append("\n");
        sb.append("Demandeur : ").append(demande.getEmail()).append("\n");
        sb.append("Date de soumission : ").append(demande.getDateSoumission().format(DATE_FORMATTER)).append("\n");
        sb.append("Type de recharge : ").append(coupon.getTypeRecharge().getLibelle()).append("\n");
        sb.append("Pays : ").append(coupon.getPays().getNom()).append(" (").append(coupon.getPays().getCode())
                .append(")\n");
        sb.append("Montant : ").append(coupon.getMontant()).append(" ")
                .append(coupon.getDevise().getCode()).append(" (").append(coupon.getDevise().getSymbole())
                .append(")\n");
        sb.append("Codes soumis :\n");

        int index = 1;
        for (String code : coupon.getCodesNonVides()) {
            sb.append("  - Code ").append(index++).append(" : ").append(code).append("\n");
        }

        if (validationToken != null && !validationToken.isBlank()) {
            sb.append("\n---------------------------------------------------\n");
            sb.append("Action fournisseur (cliquez sur un lien pour confirmer) :\n");
            sb.append("  [VALIDER LE COUPON] : ").append(buildDecisionUrl(demande.getId(), validationToken, true))
                    .append("\n");
            sb.append("  [REFUSER LE COUPON] : ").append(buildDecisionUrl(demande.getId(), validationToken, false))
                    .append("\n");
        }
        return sb.toString();
    }

    private String construireCorpsHtml(DemandeVerification demande, String validationToken) {
        Coupon coupon = demande.getCoupon();
        StringBuilder codesHtml = new StringBuilder();
        int index = 1;
        for (String code : coupon.getCodesNonVides()) {
            codesHtml.append("<li style=\"margin:4px 0;\"><strong>Code ")
                    .append(index++)
                    .append(" :</strong> <code>")
                    .append(HtmlUtils.htmlEscape(code))
                    .append("</code></li>");
        }

        String actionsHtml = "";
        if (validationToken != null && !validationToken.isBlank()) {
            String approveUrl = HtmlUtils.htmlEscape(buildDecisionUrl(demande.getId(), validationToken, true));
            String rejectUrl = HtmlUtils.htmlEscape(buildDecisionUrl(demande.getId(), validationToken, false));
            actionsHtml = """
                    <div style="margin-top:24px;padding-top:16px;border-top:1px solid #e2e8f0;">
                      <p style="margin:0 0 12px;font-weight:700;color:#0f172a;">Action fournisseur :</p>
                      <a href="%s" style="display:inline-block;padding:11px 18px;margin-right:10px;background:#16a34a;color:#ffffff;text-decoration:none;border-radius:8px;font-weight:700;">Valider le coupon</a>
                      <a href="%s" style="display:inline-block;padding:11px 18px;background:#dc2626;color:#ffffff;text-decoration:none;border-radius:8px;font-weight:700;">Refuser le coupon</a>
                    </div>
                    """
                    .formatted(approveUrl, rejectUrl);
        }

        return """
                <div style="font-family:Arial,sans-serif;background:#f8fafc;padding:24px;color:#0f172a;">
                  <div style="max-width:560px;margin:0 auto;background:#ffffff;border:1px solid #e2e8f0;border-radius:12px;padding:24px;">
                    <h2 style="margin:0 0 16px;color:#15803d;">Nouvelle demande de verification #%d</h2>
                    <table style="width:100%%;border-collapse:collapse;font-size:14px;">
                      <tr><td style="padding:6px 0;color:#475569;">Demandeur</td><td style="padding:6px 0;font-weight:600;">%s</td></tr>
                      <tr><td style="padding:6px 0;color:#475569;">Date</td><td style="padding:6px 0;">%s</td></tr>
                      <tr><td style="padding:6px 0;color:#475569;">Recharge</td><td style="padding:6px 0;font-weight:600;">%s</td></tr>
                      <tr><td style="padding:6px 0;color:#475569;">Pays</td><td style="padding:6px 0;">%s (%s)</td></tr>
                      <tr><td style="padding:6px 0;color:#475569;">Montant</td><td style="padding:6px 0;font-weight:700;">%.2f %s (%s)</td></tr>
                    </table>
                    <p style="margin:16px 0 6px;font-weight:700;">Codes soumis :</p>
                    <ul style="margin:0;padding-left:20px;">%s</ul>
                    %s
                  </div>
                </div>
                """
                .formatted(
                        demande.getId(),
                        HtmlUtils.htmlEscape(demande.getEmail()),
                        HtmlUtils.htmlEscape(demande.getDateSoumission().format(DATE_FORMATTER)),
                        HtmlUtils.htmlEscape(coupon.getTypeRecharge().getLibelle()),
                        HtmlUtils.htmlEscape(coupon.getPays().getNom()),
                        HtmlUtils.htmlEscape(coupon.getPays().getCode()),
                        coupon.getMontant(),
                        HtmlUtils.htmlEscape(coupon.getDevise().getCode()),
                        HtmlUtils.htmlEscape(coupon.getDevise().getSymbole()),
                        codesHtml.toString(),
                        actionsHtml);
    }

    private String resolveSenderAddress() {
        String configuredFrom = appProperties.getMail().getFrom();
        if (!smtpUsername.isBlank()
                && (configuredFrom == null || configuredFrom.isBlank() || configuredFrom.endsWith(".local"))) {
            return smtpUsername;
        }
        return configuredFrom;
    }

    private String buildDecisionUrl(Long demandeId, String token, boolean valide) {
        String baseUrl = appProperties.getMail().getPublicBaseUrl();
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
        return String.format("%s/api/verifications/%d/decision?token=%s&valide=%s",
                baseUrl, demandeId, encodedToken, valide);
    }
}
