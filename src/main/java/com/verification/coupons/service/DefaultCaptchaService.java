package com.verification.coupons.service;

import com.verification.coupons.config.AppProperties;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Validation CAPTCHA configurable :
 * - desactive par defaut (app.captcha.enabled=false) ;
 * - supporte Cloudflare Turnstile (provider=turnstile) et Google reCAPTCHA (provider=recaptcha).
 */
@Service
public class DefaultCaptchaService implements CaptchaService {

    private static final Logger log = LoggerFactory.getLogger(DefaultCaptchaService.class);
    private static final String TURNSTILE_URL = "https://challenges.cloudflare.com/turnstile/v0/siteverify";
    private static final String RECAPTCHA_URL = "https://www.google.com/recaptcha/api/siteverify";

    private final AppProperties appProperties;
    private final RestClient restClient;

    public DefaultCaptchaService(AppProperties appProperties, RestClient.Builder restClientBuilder) {
        this.appProperties = appProperties;
        this.restClient = restClientBuilder.build();
    }

    @Override
    public boolean verifierCaptcha(String captchaToken) {
        if (!appProperties.getCaptcha().isEnabled()) {
            log.debug("CAPTCHA desactive (app.captcha.enabled=false) : validation automatique.");
            return true;
        }

        String secretKey = appProperties.getCaptcha().getSecretKey();
        if (captchaToken == null || captchaToken.isBlank() || secretKey == null || secretKey.isBlank()) {
            return false;
        }

        String provider = appProperties.getCaptcha().getProvider() == null
                ? "none"
                : appProperties.getCaptcha().getProvider().trim().toLowerCase();

        String verifyUrl = switch (provider) {
            case "turnstile" -> TURNSTILE_URL;
            case "recaptcha" -> RECAPTCHA_URL;
            default -> null;
        };

        if (verifyUrl == null) {
            log.warn("CAPTCHA active mais fournisseur inconnu '{}'.", provider);
            return false;
        }

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("secret", secretKey);
        formData.add("response", captchaToken.trim());

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri(verifyUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formData)
                    .retrieve()
                    .body(Map.class);
            return response != null && Boolean.TRUE.equals(response.get("success"));
        } catch (RestClientException ex) {
            log.error("Erreur lors de la verification CAPTCHA ({}): {}", provider, ex.getMessage());
            return false;
        }
    }
}
