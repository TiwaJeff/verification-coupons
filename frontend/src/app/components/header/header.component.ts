import { Component, ElementRef, HostListener, inject, input, output, signal } from '@angular/core';
import { BRAND_THEME_CLASSES, DEFAULT_BRAND_THEME_CLASS } from '../../config/app.constants';
import { Language } from '../../models/i18n.models';
import { TypeRecharge } from '../../models/verification.models';
import { I18nService } from '../../services/i18n.service';
import { FlagIconComponent } from '../flag-icon/flag-icon.component';

@Component({
  selector: 'app-header',
  imports: [FlagIconComponent],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css',
})
export class HeaderComponent {
  readonly i18n = inject(I18nService);
  private readonly hostRef = inject(ElementRef<HTMLElement>);

  readonly brands = input<TypeRecharge[]>([]);
  readonly selectedBrandId = input<number | null>(null);

  readonly brandSelected = output<number>();
  readonly languageMenuOpen = signal(false);

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    if (!this.hostRef.nativeElement.contains(event.target as Node)) {
      this.languageMenuOpen.set(false);
    }
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.languageMenuOpen.set(false);
  }

  getNormalizedIcon(iconKey: string | null | undefined): string {
    return (iconKey ?? '').trim().toLowerCase();
  }

  getBrandButtonClasses(brand: TypeRecharge): string {
    const iconKey = this.getNormalizedIcon(brand.icone);
    const themeClass = BRAND_THEME_CLASSES[iconKey] ?? DEFAULT_BRAND_THEME_CLASS;
    const selectedClass = this.selectedBrandId() === brand.id ? ' selected' : '';
    return `brand-badge ${themeClass}${selectedClass}`;
  }

  toggleLanguageMenu(): void {
    this.languageMenuOpen.update((open) => !open);
  }

  selectLanguage(lang: Language): void {
    this.i18n.setLanguage(lang);
    this.languageMenuOpen.set(false);
  }

  selectBrand(brandId: number): void {
    this.brandSelected.emit(brandId);
  }
}