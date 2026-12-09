import { Component, computed, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import {
  FOOTER_LEGAL_NOTICE,
  FOOTER_SERVICE_BRANDS,
  FOOTER_SOCIAL_NETWORKS,
} from '../../config/footer.config';
import { I18nService } from '../../services/i18n.service';

@Component({
  selector: 'app-footer',
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.css',
})
export class FooterComponent {
  readonly i18n = inject(I18nService);
  readonly appName = environment.appName;
  readonly socialNetworks = FOOTER_SOCIAL_NETWORKS;
  readonly legalNotice = FOOTER_LEGAL_NOTICE;

  readonly serviceItems = computed<readonly string[]>(() => [
    ...FOOTER_SERVICE_BRANDS,
    this.i18n.t.servicesMore,
  ]);
}
