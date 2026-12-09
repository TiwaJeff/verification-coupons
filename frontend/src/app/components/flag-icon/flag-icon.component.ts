import { Component, computed, input } from '@angular/core';
import { FLAG_SHAPES, FlagShape, LANGUAGE_TO_FLAG_CODE } from '../../config/flags.config';

@Component({
  selector: 'app-flag-icon',
  templateUrl: './flag-icon.component.html',
  styleUrl: './flag-icon.component.css',
})
export class FlagIconComponent {
  readonly code = input.required<string>();
  readonly size = input<'sm' | 'md'>('md');

  readonly normalizedCode = computed(() => {
    const raw = this.code().trim();
    const mapped = LANGUAGE_TO_FLAG_CODE[raw.toLowerCase()];
    return (mapped ?? raw).toUpperCase();
  });

  readonly shape = computed<FlagShape | null>(() => {
    return FLAG_SHAPES[this.normalizedCode()] ?? null;
  });

  bandHeight(total: number): number {
    return 18 / total;
  }
}
