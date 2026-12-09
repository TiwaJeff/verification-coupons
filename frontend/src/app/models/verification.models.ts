export interface Pays {
  id: number;
  code: string;
  nom: string;
}

export interface Devise {
  id: number;
  code: string;
  symbole: string;
}

export interface TypeRecharge {
  id: number;
  libelle: string;
  icone: string;
}

export interface ReferentielsResponse {
  pays: Pays[];
  devises: Devise[];
  typesRecharge: TypeRecharge[];
}

export interface ChoixValue {
  typeRechargeId: number | null;
  paysId: number | null;
  deviseId: number | null;
}

export type CodeFieldKey = 'code1' | 'code2' | 'code3' | 'code4';

export interface CodeFieldConfig {
  readonly key: CodeFieldKey;
  readonly required: boolean;
}

export interface CodesValue {
  montant: number | null;
  code1: string;
  code2: string;
  code3: string;
  code4: string;
}

export interface CouponPayload {
  montant: number;
  code1: string;
  code2?: string;
  code3?: string;
  code4?: string;
  typeRechargeId: number;
  paysId: number;
  deviseId: number;
}

export interface VerificationRequest {
  email: string;
  captchaToken: string;
  coupon: CouponPayload;
}

export type StatutVerification = 'EN_ATTENTE' | 'VALIDE' | 'REFUSE';

export interface ResultatResponse {
  demandeId: number | null;
  valide: boolean;
  statut?: StatutVerification;
  message: string;
  dateCreation: string;
}

export type FormValidationErrorKey = 'validationError' | 'invalidEmailError' | 'captchaError';
