import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { vi } from 'vitest';
import { App } from './app';
import { API_ENDPOINTS, FORM_CONSTRAINTS } from './config/app.constants';

describe('App', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    vi.useFakeTimers();
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    vi.useRealTimers();
    httpMock.verify();
  });

  it('should render all 8 currencies, show thank-you view after submit, and return to form', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    const req = httpMock.expectOne(API_ENDPOINTS.referentiels);
    req.flush({
      pays: [
        { id: 1, code: 'FR', nom: 'France' },
        { id: 2, code: 'US', nom: 'Amerique' },
      ],
      devises: [
        { id: 1, code: 'USD', symbole: '$' },
        { id: 2, code: 'EUR', symbole: '€' },
        { id: 3, code: 'CHF', symbole: 'CHF' },
        { id: 4, code: 'PLN', symbole: 'zł' },
        { id: 5, code: 'SEK', symbole: 'kr' },
        { id: 6, code: 'NOK', symbole: 'kr' },
        { id: 7, code: 'DKK', symbole: 'kr' },
        { id: 8, code: 'GBP', symbole: '£' },
        { id: 9, code: 'XAF', symbole: 'FCFA' },
      ],
      typesRecharge: [
        { id: 1, libelle: 'Transcash', icone: 'transcash' },
        { id: 2, libelle: 'Apple Gift Card', icone: 'apple' },
        { id: 3, libelle: 'Toneo First', icone: 'toneo' },
      ],
    });

    fixture.detectChanges();
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Vérification de Coupon');

    const brandButtons = compiled.querySelectorAll('.brand-badge');
    expect(brandButtons.length).toBe(2);

    const typeOptions = compiled.querySelectorAll('#typeRecharge option');
    expect(typeOptions.length).toBe(3);
    expect(typeOptions[1].textContent?.trim()).toBe('TRANSCASH');
    expect(typeOptions[2].textContent?.trim()).toBe('APPLE GIFT CARD');

    const deviseOptions = Array.from(compiled.querySelectorAll('#devise option')).map((o) =>
      o.textContent?.trim(),
    );
    expect(deviseOptions).toEqual([
      '---- Devise ----',
      'Dollar ($)',
      'EURO (€)',
      'FRANC SUISSE (CHF)',
      'PLN (zł)',
      'SEK (kr)',
      'NOK (kr)',
      'DKK (kr)',
      'GBP (£)',
    ]);

    (brandButtons[0] as HTMLButtonElement).click();
    fixture.detectChanges();
    await fixture.whenStable();
    expect(brandButtons[0].classList.contains('selected')).toBe(true);

    const paysTrigger = compiled.querySelector('#pays') as HTMLButtonElement;
    paysTrigger.click();
    fixture.detectChanges();
    const countryOptions = compiled.querySelectorAll('.country-option');
    expect(countryOptions.length).toBe(3);
    (countryOptions[2] as HTMLButtonElement).click();
    fixture.detectChanges();

    const deviseSelect = compiled.querySelector('#devise') as HTMLSelectElement;
    deviseSelect.value = deviseSelect.options[2].value;
    deviseSelect.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    const montantInput = compiled.querySelector('#montant') as HTMLInputElement;
    montantInput.value = '50';
    montantInput.dispatchEvent(new Event('input'));

    const code1Input = compiled.querySelector('#code1') as HTMLInputElement;
    code1Input.value = 'CODE-1234';
    code1Input.dispatchEvent(new Event('input'));

    const emailInput = compiled.querySelector('#email') as HTMLInputElement;
    emailInput.value = 'not-an-email';
    emailInput.dispatchEvent(new Event('input'));
    emailInput.dispatchEvent(new Event('blur'));
    fixture.detectChanges();
    expect(compiled.querySelector('.field-error')).not.toBeNull();

    emailInput.value = 'client@example.com';
    emailInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(compiled.querySelector('.field-error')).toBeNull();

    const captchaBox = compiled.querySelector('.captcha-box') as HTMLElement;
    captchaBox.click();
    fixture.detectChanges();

    const submitBtn = compiled.querySelector('.btn-submit') as HTMLButtonElement;
    submitBtn.click();
    fixture.detectChanges();

    const postReq = httpMock.expectOne(API_ENDPOINTS.verifications);
    expect(postReq.request.method).toBe('POST');
    postReq.flush({
      demandeId: 42,
      valide: false,
      statut: 'EN_ATTENTE',
      message: 'En attente de validation.',
      dateCreation: '2026-12-08T12:35:00',
    });

    fixture.detectChanges();
    expect(compiled.querySelector('.thank-you-view')).not.toBeNull();
    expect(compiled.querySelector('.thank-you-title')?.textContent).toContain('Merci pour votre demande !');
    expect(compiled.querySelector('.thank-you-body')?.textContent).toContain(
      'Votre recharge a été enregistrée avec succès.',
    );
    expect(compiled.querySelector('.thank-you-body')?.textContent).toContain(
      'Vous recevrez un email de confirmation sous peu.',
    );
    expect(compiled.querySelector('.btn-back-home')?.textContent).toContain("Retour à l'accueil");

    vi.advanceTimersByTime(FORM_CONSTRAINTS.statusPollingIntervalMs);
    const pollReq = httpMock.expectOne(`${API_ENDPOINTS.verifications}/42`);
    expect(pollReq.request.method).toBe('GET');
    pollReq.flush({
      demandeId: 42,
      valide: true,
      statut: 'VALIDE',
      message: 'Coupon valide !',
      dateCreation: '2026-12-08T12:36:00',
    });

    fixture.detectChanges();
    expect(compiled.querySelector('.thank-you-title')?.textContent).toContain('Coupon validé !');

    (compiled.querySelector('.btn-back-home') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(compiled.querySelector('h1')?.textContent).toContain('Vérification de Coupon');
    expect(compiled.querySelector('.thank-you-view')).toBeNull();
  });
});
