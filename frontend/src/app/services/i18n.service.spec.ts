import { TestBed } from '@angular/core/testing';
import { I18nService } from './i18n.service';

describe('I18nService', () => {
  let service: I18nService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(I18nService);
  });

  it('should load French translations by default and switch across world languages', () => {
    expect(service.language()).toBe('fr');
    expect(service.t.formTitle).toBe('Vérification de Coupon');
    expect(service.languages.length).toBe(13);

    service.setLanguage('en');
    expect(service.language()).toBe('en');
    expect(service.t.formTitle).toBe('Coupon Verification');

    service.setLanguage('es');
    expect(service.t.formTitle).toBe('Verificación de Cupón');

    service.setLanguage('ar');
    expect(service.t.formTitle).toBe('التحقق من القسيمة');
  });

  it('should format placeholders dynamically', () => {
    const formatted = service.format(service.t.codeOptionalPlaceholder, { index: 2 });
    expect(formatted).toBe('Code 2 (optionnel)');
  });
});
