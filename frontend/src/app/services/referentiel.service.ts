import { Injectable, inject, signal } from '@angular/core';
import {
  AFRICAN_COUNTRY_CODES,
  BRAND_DISPLAY_ORDER,
  CURRENCY_DISPLAY_MAP,
  EXCLUDED_BRAND_ICONS,
} from '../config/referentiels.config';
import { Devise, Pays, TypeRecharge } from '../models/verification.models';
import { VerificationService } from './verification.service';

@Injectable({
  providedIn: 'root',
})
export class ReferentielService {
  private readonly verificationService = inject(VerificationService);

  private readonly _typesRecharge = signal<TypeRecharge[]>([]);
  private readonly _paysList = signal<Pays[]>([]);
  private readonly _devises = signal<Devise[]>([]);
  private readonly _loading = signal<boolean>(false);
  private readonly _hasLoadError = signal<boolean>(false);
  private loaded = false;

  readonly typesRecharge = this._typesRecharge.asReadonly();
  readonly paysList = this._paysList.asReadonly();
  readonly devises = this._devises.asReadonly();
  readonly loading = this._loading.asReadonly();
  readonly hasLoadError = this._hasLoadError.asReadonly();

  loadReferentiels(force = false): void {
    if (this.loaded && !force) {
      return;
    }

    this._loading.set(true);
    this._hasLoadError.set(false);

    this.verificationService.getReferentiels().subscribe({
      next: (data) => {
        this._typesRecharge.set(this.sortTypesRecharge(data.typesRecharge));
        this._paysList.set(this.sortCountries(data.pays));
        this._devises.set(this.filterAllowedCurrencies(data.devises));
        this._loading.set(false);
        this.loaded = true;
      },
      error: () => {
        this._loading.set(false);
        this._hasLoadError.set(true);
      },
    });
  }

  private sortTypesRecharge(types: TypeRecharge[]): TypeRecharge[] {
    return types
      .filter((item) => !EXCLUDED_BRAND_ICONS.has((item.icone ?? '').trim().toLowerCase()))
      .sort((a, b) => {
        const orderA = BRAND_DISPLAY_ORDER[(a.icone ?? '').trim().toLowerCase()] ?? Number.MAX_SAFE_INTEGER;
        const orderB = BRAND_DISPLAY_ORDER[(b.icone ?? '').trim().toLowerCase()] ?? Number.MAX_SAFE_INTEGER;
        if (orderA !== orderB) {
          return orderA - orderB;
        }
        return a.libelle.localeCompare(b.libelle, 'fr');
      });
  }

  private sortCountries(pays: Pays[]): Pays[] {
    return pays
      .filter((item) => !AFRICAN_COUNTRY_CODES.has((item.code ?? '').trim().toUpperCase()))
      .sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
  }

  private filterAllowedCurrencies(devises: Devise[]): Devise[] {
    return devises
      .filter((item) => {
        const code = (item.code ?? '').trim().toUpperCase();
        return code in CURRENCY_DISPLAY_MAP;
      })
      .sort((a, b) => {
        const orderA = CURRENCY_DISPLAY_MAP[a.code.toUpperCase()]?.order ?? Number.MAX_SAFE_INTEGER;
        const orderB = CURRENCY_DISPLAY_MAP[b.code.toUpperCase()]?.order ?? Number.MAX_SAFE_INTEGER;
        return orderA - orderB;
      });
  }
}
