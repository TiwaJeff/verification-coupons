import { Component, OnInit, inject, signal } from '@angular/core';
import { FooterComponent } from './components/footer/footer.component';
import { HeaderComponent } from './components/header/header.component';
import { RechargeFormComponent } from './components/recharge-form/recharge-form.component';
import { I18nService } from './services/i18n.service';
import { ReferentielService } from './services/referentiel.service';

@Component({
  selector: 'app-root',
  imports: [HeaderComponent, RechargeFormComponent, FooterComponent],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  readonly i18n = inject(I18nService);
  readonly referentielService = inject(ReferentielService);

  readonly selectedBrandId = signal<number | null>(null);

  ngOnInit(): void {
    this.referentielService.loadReferentiels();
  }

  onBrandSelected(brandId: number | null): void {
    this.selectedBrandId.set(brandId);
  }
}
