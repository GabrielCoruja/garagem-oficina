import { Component, inject } from '@angular/core';
import type { Withdrawal } from '../core/models';
import { inner, partLabel, since } from '../core/text';
import { partPicture } from '../core/transport';
import { Workshop } from '../core/workshop';

/** Últimas saídas de peças: pedidos da Loja, revisões e balcão. */
@Component({
  selector: 'app-exits',
  template: `
    <h2 class="subtitulo">Saiu da gaveta</h2>
    @if (workshop.withdrawals().length === 0) { <p>Nenhuma peça saiu ainda.</p> }
    <ul>
      @for (item of workshop.withdrawals().slice(0, 5); track item.id) {
        <li [class.returned]="item.status === 'RETURNED'">
          <span class="pictures">@for (part of item.items.slice(0, 3); track part.sku) { <img [src]="picture(part.sku)" alt="" width="44" height="44" /> }</span>
          <span class="about"><strong>{{ title(item) }}</strong><span>{{ content(item) }}</span></span>
          <span class="when">{{ item.status === 'RETURNED' ? 'devolvida' : since(item.createdAt) }}</span>
        </li>
      }
    </ul>
  `,
  styleUrl: './exits.css',
})
export class Exits {
  protected readonly workshop = inject(Workshop);
  protected readonly picture = partPicture;
  protected readonly since = since;

  protected title({ reason, reference }: Withdrawal): string {
    if (reason === 'ORDER') return 'Pedido da Loja';
    return reason === 'MAINTENANCE' ? `Revisão ${reference}` : 'Venda no balcão';
  }

  protected content({ items }: Withdrawal): string {
    return items.map((item) => `${item.quantity} ${inner(partLabel(item.name))}`).join(', ');
  }
}
