import { Component, computed, effect, inject, signal, untracked } from '@angular/core';
import type { Part } from '../core/models';
import { digits, partLabel, price } from '../core/text';
import { isDare, partPicture } from '../core/transport';
import { Workshop } from '../core/workshop';

/** O gaveteiro: doze peças, cada uma com o estoque aceso na frente da gaveta. */
@Component({
  selector: 'app-drawers',
  templateUrl: './drawers.html',
  styleUrl: './drawers.css',
  host: { '[class.dare]': 'isDare' },
})
export class Drawers {
  private readonly workshop = inject(Workshop);
  protected readonly text = { digits, partLabel, price, partPicture };
  protected readonly isDare = isDare;

  protected readonly parts = this.workshop.parts;
  private readonly chosen = signal<string | null>(null);
  protected readonly open = computed(() => this.parts().find((part) => part.sku === this.chosen())
    // Sem escolha, abre a gaveta que mais precisa de reposição
    ?? [...this.parts()].sort((a, b) => a.stock - a.minimumStock - (b.stock - b.minimumStock))[0]);
  protected readonly quantity = signal(5);
  protected readonly busy = signal(false);
  /** Gavetas que acabaram de mudar, para piscar. */
  protected readonly changed = signal<ReadonlySet<string>>(new Set());
  /** Gaveta que a API não deixou abrir, para sacudir. */
  protected readonly locked = signal<string | null>(null);
  private known = new Map<string, number>();

  constructor() {
    effect(() => {
      const parts = this.parts();
      untracked(() => {
        const moved = parts.filter((part) => this.known.has(part.sku) && this.known.get(part.sku) !== part.stock);
        this.known = new Map(parts.map((part) => [part.sku, part.stock]));
        if (moved.length === 0) return;
        this.changed.set(new Set(moved.map((part) => part.sku)));
        setTimeout(() => this.changed.set(new Set()), 1400);
      });
    });
  }

  protected level(part: Part): 'empty' | 'low' | 'fine' {
    if (part.stock === 0) return 'empty';
    return part.stock <= part.minimumStock ? 'low' : 'fine';
  }

  protected choose(part: Part): void {
    this.chosen.set(part.sku);
    this.quantity.set(5);
  }

  protected step(delta: number): void {
    this.quantity.update((value) => Math.min(99, Math.max(1, value + delta)));
  }

  protected async restock(part: Part): Promise<void> {
    this.busy.set(true);
    this.chosen.set(part.sku);
    const open = await this.workshop.restock(part, this.quantity());
    this.busy.set(false);
    if (open) return;
    this.locked.set(part.sku);
    setTimeout(() => this.locked.set(null), 1100);
  }
}
