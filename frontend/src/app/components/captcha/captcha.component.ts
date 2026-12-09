import { Component, inject, model, output } from '@angular/core';
import { environment } from '../../../environments/environment';
import { I18nService } from '../../services/i18n.service';

@Component({
  selector: 'app-captcha',
  templateUrl: './captcha.component.html',
  styleUrl: './captcha.component.css',
})
export class CaptchaComponent {
  readonly i18n = inject(I18nService);

  readonly verified = model<boolean>(false);
  readonly tokenChange = output<string>();

  onCheckboxClick(event: MouseEvent): void {
    event.stopPropagation();
    this.toggle();
  }

  toggle(): void {
    const next = !this.verified();
    this.verified.set(next);
    this.tokenChange.emit(next ? environment.captchaPlaceholderToken : '');
  }
}
