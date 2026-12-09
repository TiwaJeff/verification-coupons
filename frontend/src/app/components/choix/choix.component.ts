import {
  Component,
  ElementRef,
  HostListener,
  computed,
  inject,
  input,
  model,
  signal,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CURRENCY_DISPLAY_MAP } from '../../config/referentiels.config';
import { ChoixValue, Devise, Pays, TypeRecharge } from '../../models/verification.models';
import { I18nService } from '../../services/i18n.service';
import { createEmptyChoix } from '../../utils/coupon-form.utils';
import { FlagIconComponent } from '../flag-icon/flag-icon.component';

@Component({
  selector: 'app-choix',
  imports: [FormsModule, FlagIconComponent],
  templateUrl: './choix.component.html',
  styleUrl: './choix.component.css',
})
export class ChoixComponent {
  readonly i18n = inject(I18nService);
  private readonly hostRef = inject(ElementRef<HTMLElement>);

  readonly typesRecharge = input<TypeRecharge[]>([]);
  readonly paysList = input<Pays[]>([]);
  readonly devises = input<Devise[]>([]);
  readonly value = model<ChoixValue>(createEmptyChoix());

  readonly countryMenuOpen = signal(false);

  readonly selectedPays = computed<Pays | null>(() => {
    const id = this.value().paysId;
    if (id === null) {
      return null;
    }
    return this.paysList().find((pays) => pays.id === id) ?? null;
  });

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    if (!this.hostRef.nativeElement.contains(event.target as Node)) {
      this.countryMenuOpen.set(false);
    }
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.countryMenuOpen.set(false);
  }

  toggleCountryMenu(): void {
    this.countryMenuOpen.update((open) => !open);
  }

  selectCountry(paysId: number | null): void {
    this.updateField('paysId', paysId);
    this.countryMenuOpen.set(false);
  }

  getCurrencyLabel(devise: Devise): string {
    const code = (devise.code ?? '').trim().toUpperCase();
    return CURRENCY_DISPLAY_MAP[code]?.label ?? `${devise.code} (${devise.symbole})`;
  }

  updateField<K extends keyof ChoixValue>(field: K, newValue: ChoixValue[K]): void {
    this.value.update((current) => ({
      ...current,
      [field]: newValue,
    }));
  }
}
