import {
  buildVerificationRequest,
  createEmptyChoix,
  createEmptyCodes,
  isValidEmail,
  validateVerificationForm,
} from './coupon-form.utils';

describe('coupon-form.utils', () => {
  it('should strictly validate standard email formats', () => {
    expect(isValidEmail('client@example.com')).toBe(true);
    expect(isValidEmail('first.last+tag@sub.domain.fr')).toBe(true);
    expect(isValidEmail('invalid-email')).toBe(false);
    expect(isValidEmail('user@domain')).toBe(false);
    expect(isValidEmail('user@domain.c')).toBe(false);
    expect(isValidEmail('user..name@domain.com')).toBe(false);
  });

  it('should return validationError when required fields are missing', () => {
    const error = validateVerificationForm(
      createEmptyChoix(),
      createEmptyCodes(),
      'user@example.com',
      true,
    );
    expect(error).toBe('validationError');
  });

  it('should return invalidEmailError when email format is invalid', () => {
    const error = validateVerificationForm(
      { typeRechargeId: 1, paysId: 1, deviseId: 1 },
      { montant: 50, code1: 'ABC123', code2: '', code3: '', code4: '' },
      'invalid-email',
      true,
    );
    expect(error).toBe('invalidEmailError');
  });

  it('should return captchaError when captcha is not verified', () => {
    const error = validateVerificationForm(
      { typeRechargeId: 1, paysId: 1, deviseId: 1 },
      { montant: 50, code1: 'ABC123', code2: '', code3: '', code4: '' },
      'user@example.com',
      false,
    );
    expect(error).toBe('captchaError');
  });

  it('should return null when all inputs are valid', () => {
    const error = validateVerificationForm(
      { typeRechargeId: 1, paysId: 2, deviseId: 3 },
      { montant: 25, code1: 'CODE-1', code2: '', code3: '', code4: '' },
      'user@example.com',
      true,
    );
    expect(error).toBeNull();
  });

  it('should build a trimmed VerificationRequest omitting blank optional codes', () => {
    const request = buildVerificationRequest(
      { typeRechargeId: 1, paysId: 2, deviseId: 3 },
      { montant: 100, code1: ' C1 ', code2: '   ', code3: ' C3 ', code4: '' },
      '  client@example.com  ',
      'token-123',
    );

    expect(request).toEqual({
      email: 'client@example.com',
      captchaToken: 'token-123',
      coupon: {
        montant: 100,
        code1: 'C1',
        code2: undefined,
        code3: 'C3',
        code4: undefined,
        typeRechargeId: 1,
        paysId: 2,
        deviseId: 3,
      },
    });
  });
});
