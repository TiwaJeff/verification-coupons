import { TestBed } from '@angular/core/testing';
import { TypeRecharge } from '../../models/verification.models';
import { I18nService } from '../../services/i18n.service';
import { HeaderComponent } from './header.component';

describe('HeaderComponent', () => {
  const sampleBrands: TypeRecharge[] = [
    { id: 1, libelle: 'Transcash', icone: 'transcash' },
    { id: 2, libelle: 'Apple Gift Card', icone: 'apple' },
    { id: 3, libelle: 'Steam', icone: 'steam' },
    { id: 4, libelle: 'Custom Card', icone: 'custom' },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HeaderComponent],
    }).compileComponents();
  });

  it('should render all brands with appropriate theme classes and fallback', () => {
    const fixture = TestBed.createComponent(HeaderComponent);
    fixture.componentRef.setInput('brands', sampleBrands);
    fixture.componentRef.setInput('selectedBrandId', 2);
    fixture.detectChanges();

    const buttons = fixture.nativeElement.querySelectorAll('.brand-badge') as NodeListOf<HTMLButtonElement>;
    expect(buttons.length).toBe(4);
    expect(buttons[0].classList.contains('badge-white')).toBe(true);
    expect(buttons[1].classList.contains('badge-apple')).toBe(true);
    expect(buttons[1].classList.contains('selected')).toBe(true);
    expect(buttons[1].getAttribute('aria-pressed')).toBe('true');
    expect(buttons[1].textContent).toContain('Gift Card');
    expect(buttons[2].classList.contains('badge-steam')).toBe(true);
    expect(buttons[3].classList.contains('badge-default')).toBe(true);
    expect(buttons[3].textContent).toContain('Custom Card');
  });

  it('should display a flag icon in front of language and switch language via dropdown', () => {
    const fixture = TestBed.createComponent(HeaderComponent);
    const i18n = TestBed.inject(I18nService);
    fixture.componentRef.setInput('brands', sampleBrands);
    fixture.detectChanges();

    const emitted: number[] = [];
    fixture.componentInstance.brandSelected.subscribe((id) => emitted.push(id));

    const firstButton = fixture.nativeElement.querySelector('.brand-badge') as HTMLButtonElement;
    firstButton.click();
    expect(emitted).toEqual([1]);

    const langPill = fixture.nativeElement.querySelector('.lang-pill') as HTMLButtonElement;
    expect(langPill.querySelector('app-flag-icon svg')).not.toBeNull();

    langPill.click();
    fixture.detectChanges();

    const options = fixture.nativeElement.querySelectorAll('.lang-option') as NodeListOf<HTMLButtonElement>;
    expect(options.length).toBe(13);
    expect(options[0].querySelector('app-flag-icon svg')).not.toBeNull();
    expect(options[1].querySelector('app-flag-icon svg')).not.toBeNull();
    expect(options[2].querySelector('app-flag-icon svg')).not.toBeNull();

    options[1].click();
    fixture.detectChanges();
    expect(i18n.language()).toBe('en');

    langPill.click();
    fixture.detectChanges();
    (fixture.nativeElement.querySelectorAll('.lang-option')[5] as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(i18n.language()).toBe('ar');
    expect(document.documentElement.dir).toBe('rtl');
  });
});
