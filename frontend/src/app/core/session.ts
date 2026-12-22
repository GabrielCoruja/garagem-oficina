import { Injectable, signal } from '@angular/core';
import type { Badge } from './models';

/** Crachá de quem está usando a oficina. Fica só na memória da página. */
@Injectable({ providedIn: 'root' })
export class Session {
  readonly badge = signal<Badge | null>(null);
}
