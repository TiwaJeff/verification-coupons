export type FlagShape =
  | { readonly kind: 'vertical'; readonly colors: readonly [string, string, string] }
  | { readonly kind: 'horizontal'; readonly colors: readonly string[]; readonly emblem?: string }
  | { readonly kind: 'nordic'; readonly bg: string; readonly cross: string; readonly innerCross?: string }
  | { readonly kind: 'swiss' }
  | { readonly kind: 'uk' }
  | { readonly kind: 'czech' }
  | { readonly kind: 'greece' }
  | { readonly kind: 'portugal' }
  | { readonly kind: 'cyprus' }
  | { readonly kind: 'malta' }
  | { readonly kind: 'china' }
  | { readonly kind: 'india' }
  | { readonly kind: 'saudi' }
  | { readonly kind: 'japan' }
  | { readonly kind: 'korea' }
  | { readonly kind: 'turkey' }
  | { readonly kind: 'usa' }
  | { readonly kind: 'canada' }
  // | { readonly kind: 'cameroon' }
  | { readonly kind: 'senegal' };

export const FLAG_SHAPES: Readonly<Record<string, FlagShape>> = {
  FR: { kind: 'vertical', colors: ['#0055A4', '#FFFFFF', '#EF4135'] },
  BE: { kind: 'vertical', colors: ['#000000', '#FAE042', '#ED2939'] },
  IT: { kind: 'vertical', colors: ['#009246', '#FFFFFF', '#CE2B37'] },
  IE: { kind: 'vertical', colors: ['#169B62', '#FFFFFF', '#FF883E'] },
  CI: { kind: 'vertical', colors: ['#F77F00', '#FFFFFF', '#009E60'] },
  RO: { kind: 'vertical', colors: ['#002B7F', '#FCD116', '#CE1126'] },

  DE: { kind: 'horizontal', colors: ['#000000', '#DD0000', '#FFCE00'] },
  AT: { kind: 'horizontal', colors: ['#ED2939', '#FFFFFF', '#ED2939'] },
  BG: { kind: 'horizontal', colors: ['#FFFFFF', '#00966E', '#D62612'] },
  EE: { kind: 'horizontal', colors: ['#0072CE', '#000000', '#FFFFFF'] },
  HU: { kind: 'horizontal', colors: ['#CE2939', '#FFFFFF', '#477050'] },
  LV: { kind: 'horizontal', colors: ['#9E3039', '#9E3039', '#FFFFFF', '#9E3039', '#9E3039'] },
  LT: { kind: 'horizontal', colors: ['#FDB913', '#006A44', '#C1272D'] },
  LU: { kind: 'horizontal', colors: ['#EA141D', '#FFFFFF', '#51ADDA'] },
  NL: { kind: 'horizontal', colors: ['#AE1C28', '#FFFFFF', '#21468B'] },
  PL: { kind: 'horizontal', colors: ['#FFFFFF', '#DC143C'] },
  RU: { kind: 'horizontal', colors: ['#FFFFFF', '#0039A6', '#D52B1E'] },
  ES: { kind: 'horizontal', colors: ['#AA151B', '#F1BF00', '#F1BF00', '#AA151B'], emblem: '#AA151B' },
  HR: { kind: 'horizontal', colors: ['#FF0000', '#FFFFFF', '#171796'], emblem: '#FF0000' },
  SK: { kind: 'horizontal', colors: ['#FFFFFF', '#0B4EA2', '#EE1C25'], emblem: '#EE1C25' },
  SI: { kind: 'horizontal', colors: ['#FFFFFF', '#005DA4', '#ED1C24'], emblem: '#005DA4' },

  DK: { kind: 'nordic', bg: '#C60C30', cross: '#FFFFFF' },
  FI: { kind: 'nordic', bg: '#FFFFFF', cross: '#003580' },
  SE: { kind: 'nordic', bg: '#006AA7', cross: '#FECC00' },
  NO: { kind: 'nordic', bg: '#BA0C2F', cross: '#FFFFFF', innerCross: '#00205B' },

  CH: { kind: 'swiss' },
  GB: { kind: 'uk' },
  CZ: { kind: 'czech' },
  GR: { kind: 'greece' },
  PT: { kind: 'portugal' },
  CY: { kind: 'cyprus' },
  MT: { kind: 'malta' },
  CN: { kind: 'china' },
  IN: { kind: 'india' },
  SA: { kind: 'saudi' },
  JP: { kind: 'japan' },
  KR: { kind: 'korea' },
  TR: { kind: 'turkey' },
  US: { kind: 'usa' },
  CA: { kind: 'canada' },
  // CM: { kind: 'cameroon' },
  SN: { kind: 'senegal' },
};

export const LANGUAGE_TO_FLAG_CODE: Readonly<Record<string, string>> = {
  fr: 'FR',
  en: 'GB',
  es: 'ES',
  zh: 'CN',
  hi: 'IN',
  ar: 'SA',
  pt: 'PT',
  ru: 'RU',
  de: 'DE',
  it: 'IT',
  ja: 'JP',
  ko: 'KR',
  tr: 'TR',
};
