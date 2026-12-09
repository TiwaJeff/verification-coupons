export interface CurrencyDisplayConfig {
  readonly label: string;
  readonly order: number;
}

export const EUROPEAN_COUNTRY_CODES: readonly string[] = [
  'DE',
  'AT',
  'BE',
  'BG',
  'CY',
  'HR',
  'DK',
  'ES',
  'EE',
  'FI',
  'FR',
  'GR',
  'HU',
  'IE',
  'IT',
  'LV',
  'LT',
  'LU',
  'MT',
  'NO',
  'NL',
  'PL',
  'PT',
  'CZ',
  'RO',
  'GB',
  'SK',
  'SI',
  'SE',
  'CH',
] as const;

export const EUROPEAN_COUNTRY_SET: ReadonlySet<string> = new Set(EUROPEAN_COUNTRY_CODES);

export const CURRENCY_DISPLAY_MAP: Readonly<Record<string, CurrencyDisplayConfig>> = {
  USD: { label: 'Dollar ($)', order: 1 },
  EUR: { label: 'EURO (€)', order: 2 },
  CHF: { label: 'FRANC SUISSE (CHF)', order: 3 },
  PLN: { label: 'PLN (zł)', order: 4 },
  SEK: { label: 'SEK (kr)', order: 5 },
  NOK: { label: 'NOK (kr)', order: 6 },
  DKK: { label: 'DKK (kr)', order: 7 },
  GBP: { label: 'GBP (£)', order: 8 },
};

export const BRAND_DISPLAY_ORDER: Readonly<Record<string, number>> = {
  amazon: 1,
  'google-play': 2,
  neosurf: 3,
  paysafecard: 4,
  pcs: 5,
  transcash: 6,
  steam: 7,
  apple: 8,
};

export const EXCLUDED_BRAND_ICONS: ReadonlySet<string> = new Set(['toneo']);

export const AFRICAN_COUNTRY_CODES: ReadonlySet<string> = new Set([
  'DZ', 'AO', 'BJ', 'BW', 'BF', 'BI', 'CV', 'CM', 'CF', 'TD', 'KM', 'CG', 'CD',
  'CI', 'DJ', 'EG', 'GQ', 'ER', 'SZ', 'ET', 'GA', 'GM', 'GH', 'GN', 'GW', 'KE',
  'LS', 'LR', 'LY', 'MG', 'MW', 'ML', 'MR', 'MU', 'MA', 'MZ', 'NA', 'NE', 'NG',
  'RW', 'ST', 'SN', 'SC', 'SL', 'SO', 'ZA', 'SS', 'SD', 'TZ', 'TG', 'TN', 'UG',
  'ZM', 'ZW',
]);
