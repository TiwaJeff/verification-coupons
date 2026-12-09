import {
  Component,
  OnDestroy,
  computed,
  effect,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subscription, switchMap, timer } from 'rxjs';
import { FORM_CONSTRAINTS } from '../../config/app.constants';
import {
  ChoixValue,
  CodesValue,
  ResultatResponse,
} from '../../models/verification.models';
import { I18nService } from '../../services/i18n.service';
import { ReferentielService } from '../../services/referentiel.service';
import { VerificationService } from '../../services/verification.service';
import {
  buildVerificationRequest,
  createEmptyChoix,
  createEmptyCodes,
  isValidEmail,
  validateVerificationForm,
} from '../../utils/coupon-form.utils';
import { CaptchaComponent } from '../captcha/captcha.component';
import { ChoixComponent } from '../choix/choix.component';
import { CodesComponent } from '../codes/codes.component';

@Component({
  selector: 'app-recharge-form',
  imports: [FormsModule, ChoixComponent, CodesComponent, CaptchaComponent],
  templateUrl: './recharge-form.component.html',
  styleUrl: './recharge-form.component.css',
})
export class RechargeFormComponent implements OnDestroy {
  readonly i18n = inject(I18nService);
  readonly referentielService = inject(ReferentielService);
  private readonly verificationService = inject(VerificationService);

  readonly selectedBrandId = input<number | null>(null);
  readonly brandIdChange = output<number | null>();

  readonly submitting = signal(false);
  readonly awaitingSupplier = signal(false);
  readonly pendingDemandeId = signal<number | null>(null);
  readonly encrypted = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly resultat = signal<ResultatResponse | null>(null);

  readonly choix = signal<ChoixValue>(createEmptyChoix());
  readonly codes = signal<CodesValue>(createEmptyCodes());
  readonly email = signal('');
  readonly emailTouched = signal(false);
  readonly captchaVerified = signal(false);
  readonly captchaToken = signal('');

  readonly emailInvalid = computed<boolean>(() => {
    const current = this.email().trim();
    return this.emailTouched() && current.length > 0 && !isValidEmail(current);
  });

  readonly displayedError = computed<string | null>(() => {
    const submitError = this.errorMessage();
    if (submitError) {
      return submitError;
    }
    return this.referentielService.hasLoadError() ? this.i18n.t.loadError : null;
  });

  private pollingSub: Subscription | null = null;

  constructor() {
    effect(() => {
      const brandId = this.selectedBrandId();
      const available = this.referentielService.typesRecharge();
      if (brandId === null || available.length === 0) {
        return;
      }

      const exists = available.some((type) => type.id === brandId);
      if (exists && this.choix().typeRechargeId !== brandId) {
        this.choix.update((current) => ({
          ...current,
          typeRechargeId: brandId,
        }));
      }
    });
  }

  ngOnDestroy(): void {
    this.stopPolling();
  }

  onChoixChange(nextChoix: ChoixValue): void {
    this.choix.set(nextChoix);
    if (nextChoix.typeRechargeId !== this.selectedBrandId()) {
      this.brandIdChange.emit(nextChoix.typeRechargeId);
    }
  }

  onEmailChange(value: string): void {
    this.email.set(value);
  }

  onEmailBlur(): void {
    this.emailTouched.set(true);
  }

  toggleEncrypt(): void {
    this.encrypted.update((prev) => !prev);
  }

  onBackToHome(): void {
    this.stopPolling();
    this.awaitingSupplier.set(false);
    this.pendingDemandeId.set(null);
    this.resultat.set(null);
    this.errorMessage.set(null);
    this.resetForm();
  }

  onSubmit(): void {
    this.emailTouched.set(true);
    this.errorMessage.set(null);
    this.resultat.set(null);
    this.stopPolling();
    this.awaitingSupplier.set(false);
    this.pendingDemandeId.set(null);

    const validationError = validateVerificationForm(
      this.choix(),
      this.codes(),
      this.email(),
      this.captchaVerified(),
    );

    if (validationError) {
      this.errorMessage.set(this.i18n.t[validationError]);
      return;
    }

    const payload = buildVerificationRequest(
      this.choix(),
      this.codes(),
      this.email(),
      this.captchaToken(),
    );

    this.submitting.set(true);

    this.verificationService.verifierCoupon(payload).subscribe({
      next: (res) => {
        this.submitting.set(false);
        const isPending = res.statut === 'EN_ATTENTE' || (!res.valide && res.statut !== 'REFUSE');

        if (isPending && res.demandeId !== null) {
          this.pendingDemandeId.set(res.demandeId);
          this.awaitingSupplier.set(true);
          this.startPolling(res.demandeId);
          return;
        }

        this.resultat.set(res);
        if (res.valide) {
          this.resetForm();
        }
      },
      error: (err) => {
        this.submitting.set(false);
        const serverMsg = err?.error?.message;
        this.errorMessage.set(serverMsg || this.i18n.t.networkError);
      },
    });
  }

  private startPolling(demandeId: number): void {
    const interval = FORM_CONSTRAINTS.statusPollingIntervalMs;
    this.pollingSub = timer(interval, interval)
      .pipe(switchMap(() => this.verificationService.getStatutVerification(demandeId)))
      .subscribe({
        next: (statusRes) => {
          if (statusRes.statut === 'EN_ATTENTE') {
            return;
          }

          this.stopPolling();
          this.awaitingSupplier.set(false);
          this.resultat.set(statusRes);

          if (statusRes.valide) {
            this.resetForm();
          }
        },
        error: () => {
          // Keep polling quietly on transient network hiccups while awaiting supplier decision.
        },
      });
  }

  private stopPolling(): void {
    if (this.pollingSub) {
      this.pollingSub.unsubscribe();
      this.pollingSub = null;
    }
  }

  private resetForm(): void {
    this.codes.set(createEmptyCodes());
    this.email.set('');
    this.emailTouched.set(false);
    this.captchaVerified.set(false);
    this.captchaToken.set('');
    this.encrypted.set(false);
  }
}
