import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { VerificationService } from './verification.service';

describe('VerificationService', () => {
  let service: VerificationService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(VerificationService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should fetch referentiels from /api/referentiels', () => {
    service.getReferentiels().subscribe((data) => {
      expect(data.pays.length).toBe(1);
      expect(data.devises[0].code).toBe('EUR');
    });

    const req = httpMock.expectOne('/api/referentiels');
    expect(req.request.method).toBe('GET');
    req.flush({
      pays: [{ id: 1, code: 'FR', nom: 'France' }],
      devises: [{ id: 1, code: 'EUR', symbole: '€' }],
      typesRecharge: [{ id: 1, libelle: 'PCS', icone: 'pcs' }],
    });
  });

  it('should post verification request to /api/verifications', () => {
    service
      .verifierCoupon({
        email: 'client@example.com',
        captchaToken: 'captcha-ok-token',
        coupon: {
          montant: 50,
          code1: 'CODE-1',
          typeRechargeId: 1,
          paysId: 1,
          deviseId: 1,
        },
      })
      .subscribe((res) => {
        expect(res.valide).toBe(true);
        expect(res.demandeId).toBe(12);
      });

    const req = httpMock.expectOne('/api/verifications');
    expect(req.request.method).toBe('POST');
    expect(req.request.body.email).toBe('client@example.com');
    req.flush({
      demandeId: 12,
      valide: true,
      statut: 'VALIDE',
      message: 'Demande transmise',
      dateCreation: '2026-12-03T11:30:00',
    });
  });

  it('should poll verification status from /api/verifications/{id}', () => {
    service.getStatutVerification(42).subscribe((res) => {
      expect(res.statut).toBe('VALIDE');
      expect(res.valide).toBe(true);
    });

    const req = httpMock.expectOne('/api/verifications/42');
    expect(req.request.method).toBe('GET');
    req.flush({
      demandeId: 42,
      valide: true,
      statut: 'VALIDE',
      message: 'Coupon valide',
      dateCreation: '2026-12-05T16:25:00',
    });
  });
});
