import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { API_ENDPOINTS } from '../config/app.constants';
import { ReferentielService } from './referentiel.service';

describe('ReferentielService', () => {
  let service: ReferentielService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ReferentielService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should exclude African countries and Toneo First, keep 3 currencies, and sort brands', () => {
    service.loadReferentiels();
    expect(service.loading()).toBe(true);

    const req = httpMock.expectOne(API_ENDPOINTS.referentiels);
    req.flush({
      pays: [
        { id: 1, code: 'FR', nom: 'France' },
        { id: 2, code: 'US', nom: 'Amerique' },
        { id: 3, code: 'DE', nom: 'Allemagne' },
        { id: 4, code: 'CA', nom: 'Canada' },
        { id: 5, code: 'CM', nom: 'Cameroun' },
        { id: 6, code: 'CI', nom: "Cote d'Ivoire" },
        { id: 7, code: 'SN', nom: 'Senegal' },
      ],
      devises: [
        { id: 1, code: 'EUR', symbole: '€' },
        { id: 2, code: 'XAF', symbole: 'FCFA' },
        { id: 3, code: 'USD', symbole: '$' },
        { id: 4, code: 'CHF', symbole: 'CHF' },
        { id: 5, code: 'GBP', symbole: '£' },
        { id: 6, code: 'NOK', symbole: 'kr' },
        { id: 7, code: 'SEK', symbole: 'kr' },
        { id: 8, code: 'DKK', symbole: 'kr' },
        { id: 9, code: 'PLN', symbole: 'zł' },
      ],
      typesRecharge: [
        { id: 1, libelle: 'Steam', icone: 'steam' },
        { id: 2, libelle: 'Amazon', icone: 'amazon' },
        { id: 3, libelle: 'Toneo First', icone: 'toneo' },
      ],
    });

    expect(service.loading()).toBe(false);
    expect(service.hasLoadError()).toBe(false);
    expect(service.paysList().map((p) => p.code)).toEqual(['DE', 'US', 'CA', 'FR']);
    expect(service.devises().map((d) => d.code)).toEqual([
      'USD',
      'EUR',
      'CHF',
      'PLN',
      'SEK',
      'NOK',
      'DKK',
      'GBP',
    ]);
    expect(service.typesRecharge().map((t) => t.icone)).toEqual(['amazon', 'steam']);

    service.loadReferentiels();
    httpMock.expectNone(API_ENDPOINTS.referentiels);
  });

  it('should set hasLoadError when loading fails', () => {
    service.loadReferentiels();

    const req = httpMock.expectOne(API_ENDPOINTS.referentiels);
    req.flush('Server Error', { status: 500, statusText: 'Internal Server Error' });

    expect(service.loading()).toBe(false);
    expect(service.hasLoadError()).toBe(true);
  });
});
