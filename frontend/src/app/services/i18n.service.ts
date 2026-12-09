import { DOCUMENT } from '@angular/common';
import { Injectable, computed, effect, inject, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { environment } from '../../environments/environment';
import arTranslations from '../i18n/ar.json';
import deTranslations from '../i18n/de.json';
import enTranslations from '../i18n/en.json';
import esTranslations from '../i18n/es.json';
import frTranslations from '../i18n/fr.json';
import hiTranslations from '../i18n/hi.json';
import itTranslations from '../i18n/it.json';
import jaTranslations from '../i18n/ja.json';
import koTranslations from '../i18n/ko.json';
import languagesConfig from '../i18n/languages.json';
import ptTranslations from '../i18n/pt.json';
import ruTranslations from '../i18n/ru.json';
import trTranslations from '../i18n/tr.json';
import zhTranslations from '../i18n/zh.json';
import { Language, LanguageOption, TranslationDict } from '../models/i18n.models';

const DICTIONARIES: Readonly<Record<Language, TranslationDict>> = {
  fr: frTranslations,
  en: enTranslations,
  es: esTranslations,
  zh: zhTranslations,
  hi: hiTranslations,
  ar: arTranslations,
  pt: ptTranslations,
  ru: ruTranslations,
  de: deTranslations,
  it: itTranslations,
  ja: jaTranslations,
  ko: koTranslations,
  tr: trTranslations,
};

@Injectable({
  providedIn: 'root',
})
export class I18nService {
  private readonly document = inject(DOCUMENT);
  private readonly titleService = inject(Title);

  readonly languages: readonly LanguageOption[] = languagesConfig as LanguageOption[];
  readonly language = signal<Language>(environment.defaultLanguage);

  readonly translations = computed<TranslationDict>(() => DICTIONARIES[this.language()]);

  readonly currentLanguageOption = computed<LanguageOption>(
    () =>
      this.languages.find((option) => option.code === this.language()) ?? this.languages[0],
  );

  constructor() {
    effect(() => {
      const lang = this.language();
      const dict = this.translations();
      this.document.documentElement.lang = lang;
      this.document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
      this.titleService.setTitle(this.format(dict.pageTitle, { appName: environment.appName }));
    });
  }

  get t(): TranslationDict {
    return this.translations();
  }

  setLanguage(lang: Language): void {
    if (lang in DICTIONARIES) {
      this.language.set(lang);
    }
  }

  format(template: string, params: Readonly<Record<string, string | number>>): string {
    return Object.entries(params).reduce(
      (result, [key, value]) => result.replaceAll(`{${key}}`, String(value)),
      template,
    );
  }
}
