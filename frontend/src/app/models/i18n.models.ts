export type Language =
  | 'fr'
  | 'en'
  | 'es'
  | 'zh'
  | 'hi'
  | 'ar'
  | 'pt'
  | 'ru'
  | 'de'
  | 'it'
  | 'ja'
  | 'ko'
  | 'tr';

export interface LanguageOption {
  readonly code: Language;
  readonly label: string;
  readonly flag: string;
}

export interface TranslationDict {
  readonly pageTitle: string;
  readonly languageAriaLabel: string;
  readonly headerTitle: string;
  readonly formTitle: string;
  readonly formSubtitle: string;
  readonly chooseRecharge: string;
  readonly rechargePlaceholder: string;
  readonly countryLabel: string;
  readonly countryPlaceholder: string;
  readonly amountLabel: string;
  readonly amountPlaceholder: string;
  readonly currencyLabel: string;
  readonly currencyPlaceholder: string;
  readonly codeLabel: string;
  readonly codeRequiredPlaceholder: string;
  readonly codeOptionalPlaceholder: string;
  readonly emailLabel: string;
  readonly emailPlaceholder: string;
  readonly encryptBtn: string;
  readonly encryptedBtn: string;
  readonly captchaLabel: string;
  readonly captchaBadge: string;
  readonly verifyBtn: string;
  readonly verifyingBtn: string;
  readonly pendingTitle: string;
  readonly pendingMessage: string;
  readonly pendingSubMessage: string;
  readonly backHomeBtn: string;
  readonly confirmedTitle: string;
  readonly footerDesc: string;
  readonly servicesTitle: string;
  readonly services: readonly string[];
  readonly servicesMore: string;
  readonly networksTitle: string;
  readonly footerCopyright: string;
  readonly validationError: string;
  readonly invalidEmailError: string;
  readonly captchaError: string;
  readonly loadError: string;
  readonly networkError: string;
  readonly referenceLabel: string;
}
