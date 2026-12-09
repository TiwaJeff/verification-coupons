import { TestBed } from '@angular/core/testing';
import { FooterComponent } from './footer.component';

describe('FooterComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FooterComponent],
    }).compileComponents();
  });

  it('should render services list, social networks, and legal notice matching design', () => {
    const fixture = TestBed.createComponent(FooterComponent);
    fixture.detectChanges();

    const el = fixture.nativeElement as HTMLElement;
    const text = el.textContent ?? '';

    expect(text).toContain('online-plt');
    expect(text).toContain('Neosurf');
    expect(text).toContain('PCS');
    expect(text).toContain('Amazon');
    expect(text).toContain('Google Play');
    expect(text).toContain('Transcash');
    expect(text).toContain('Steam');
    expect(text).toContain('Et plus...');
    expect(text).toContain('Réseaux');
    expect(text).toContain('Instagram');
    expect(text).toContain('Facebook');
    expect(text).toContain('LinkedIn');
    expect(text).toContain('Twitter');
    expect(text).toContain('Discord');
    expect(text).toContain('Vérification de Coupon. Tous droits réservés 2025 ©');
    expect(text).toContain('NS Cards France SAS');
    expect(text).toContain('10 rue Vandrezanne, 75013 Paris, France');

    expect(el.querySelectorAll('.social-icon').length).toBe(5);
    expect(el.querySelectorAll('.service-check-icon').length).toBe(7);
  });
});
