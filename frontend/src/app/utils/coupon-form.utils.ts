import { FORM_CONSTRAINTS } from '../config/app.constants';
import {
  ChoixValue,
  CodesValue,
  FormValidationErrorKey,
  VerificationRequest,
} from '../models/verification.models';

export function createEmptyChoix(): ChoixValue {
  return {
    typeRechargeId: null,
    paysId: null,
    deviseId: null,
  };
}

export function createEmptyCodes(): CodesValue {
  return {
    montant: null,
    code1: '',
    code2: '',
    code3: '',
    code4: '',
  };
}

export function isValidEmail(email: string): boolean {
  const trimmed = email.trim();
  if (!trimmed || trimmed.length > FORM_CONSTRAINTS.maxEmailLength || trimmed.includes('..')) {
    return false;
  }
  return FORM_CONSTRAINTS.emailPattern.test(trimmed);
}

export function validateVerificationForm(
  choix: ChoixValue,
  codes: CodesValue,
  email: string,
  captchaVerified: boolean,
): FormValidationErrorKey | null {
  const trimmedEmail = email.trim();
  const hasRequiredSelection =
    choix.typeRechargeId !== null && choix.paysId !== null && choix.deviseId !== null;
  const hasValidAmount = codes.montant !== null && codes.montant >= FORM_CONSTRAINTS.minAmount;
  const hasPrimaryCode = codes.code1.trim().length > 0;

  if (!hasRequiredSelection || !hasValidAmount || !hasPrimaryCode || !trimmedEmail) {
    return 'validationError';
  }

  if (!isValidEmail(trimmedEmail)) {
    return 'invalidEmailError';
  }

  if (!captchaVerified) {
    return 'captchaError';
  }

  return null;
}

export function buildVerificationRequest(
  choix: ChoixValue,
  codes: CodesValue,
  email: string,
  captchaToken: string,
): VerificationRequest {
  if (
    choix.typeRechargeId === null ||
    choix.paysId === null ||
    choix.deviseId === null ||
    codes.montant === null
  ) {
    throw new Error('Cannot build VerificationRequest with incomplete required fields.');
  }

  return {
    email: email.trim(),
    captchaToken,
    coupon: {
      montant: codes.montant,
      code1: codes.code1.trim(),
      code2: toOptionalTrimmed(codes.code2),
      code3: toOptionalTrimmed(codes.code3),
      code4: toOptionalTrimmed(codes.code4),
      typeRechargeId: choix.typeRechargeId,
      paysId: choix.paysId,
      deviseId: choix.deviseId,
    },
  };
}

function toOptionalTrimmed(value: string): string | undefined {
  const trimmed = value.trim();
  return trimmed.length > 0 ? trimmed : undefined;
}
