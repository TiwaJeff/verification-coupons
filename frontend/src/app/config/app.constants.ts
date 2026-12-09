import { CodeFieldConfig } from '../models/verification.models';
import { environment } from '../../environments/environment';

export const API_ENDPOINTS = {
  referentiels: `${environment.apiBaseUrl}/referentiels`,
  verifications: `${environment.apiBaseUrl}/verifications`,
} as const;

export const FORM_CONSTRAINTS = {
  minAmount: 0.01,
  amountStep: 0.01,
  maxEmailLength: 254,
  emailPattern:
    /^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*\.[a-zA-Z]{2,}$/,
  statusPollingIntervalMs: 3000,
} as const;

export const CODE_FIELDS: readonly CodeFieldConfig[] = [
  { key: 'code1', required: true },
  { key: 'code2', required: false },
  { key: 'code3', required: false },
  { key: 'code4', required: false },
] as const;

export const BRAND_THEME_CLASSES: Readonly<Record<string, string>> = {
  amazon: 'badge-white',
  apple: 'badge-apple',
  'google-play': 'badge-white',
  neosurf: 'badge-neosurf',
  paysafecard: 'badge-paysafe',
  pcs: 'badge-pcs',
  steam: 'badge-steam',
  transcash: 'badge-white',
};

export const DEFAULT_BRAND_THEME_CLASS = 'badge-default';
