import { Language } from '../app/models/i18n.models';

export interface AppEnvironment {
  readonly production: boolean;
  readonly apiBaseUrl: string;
  readonly appName: string;
  readonly defaultLanguage: Language;
  readonly captchaPlaceholderToken: string;
}
