import { Component, inject, input, model } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CODE_FIELDS, FORM_CONSTRAINTS } from '../../config/app.constants';
import { CodeFieldConfig, CodeFieldKey, CodesValue } from '../../models/verification.models';
import { I18nService } from '../../services/i18n.service';
import { createEmptyCodes } from '../../utils/coupon-form.utils';

@Component({
  selector: 'app-codes',
  imports: [FormsModule],
  templateUrl: './codes.component.html',
  styleUrl: './codes.component.css',
})
export class CodesComponent {
  readonly i18n = inject(I18nService);

  readonly masked = input<boolean>(false);
  readonly codeFields = input<readonly CodeFieldConfig[]>(CODE_FIELDS);
  readonly minAmount = input<number>(FORM_CONSTRAINTS.minAmount);
  readonly amountStep = input<number>(FORM_CONSTRAINTS.amountStep);
  readonly value = model<CodesValue>(createEmptyCodes());

  getCodePlaceholder(field: CodeFieldConfig, index: number): string {
    const template = field.required
      ? this.i18n.t.codeRequiredPlaceholder
      : this.i18n.t.codeOptionalPlaceholder;
    return this.i18n.format(template, { index: index + 1 });
  }

  updateMontant(raw: string | number | null): void {
    const parsed = raw === '' || raw === null ? null : Number(raw);
    this.value.update((current) => ({
      ...current,
      montant: parsed !== null && Number.isFinite(parsed) ? parsed : null,
    }));
  }

  updateCode(field: CodeFieldKey, newValue: string): void {
    this.value.update((current) => ({
      ...current,
      [field]: newValue ?? '',
    }));
  }
}
