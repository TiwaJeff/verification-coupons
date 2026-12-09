package com.verification.coupons.service;

public interface CaptchaService {
    boolean verifierCaptcha(String captchaToken);
}
