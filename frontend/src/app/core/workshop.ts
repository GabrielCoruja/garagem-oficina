import { HttpClient, type HttpErrorResponse } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { firstValueFrom, forkJoin } from 'rxjs';
import type { Badge, FleetCar, Part, ServiceOrder, Withdrawal } from './models';
import { Session } from './session';
import { capital, km, ofTheCar, theCar } from './text';
import { listen } from './transport';

export interface Notice {
  text: string;
  tone: 'good' | 'bad';
}

/** Estado da oficina e tudo o que a tela pede para a API. */
@Injectable({ providedIn: 'root' })
export class Workshop {
  private readonly http = inject(HttpClient);
  private readonly session = inject(Session);

  readonly badge = this.session.badge.asReadonly();
  readonly parts = signal<Part[]>([]);
  readonly orders = signal<ServiceOrder[]>([]);
  readonly withdrawals = signal<Withdrawal[]>([]);
  readonly fleet = signal<FleetCar[]>([]);
  readonly ready = signal(false);
  readonly notice = signal<Notice | null>(null);

  /** Revisões que ainda não terminaram: primeiro a que está no elevador, depois por ordem de chegada. */
  readonly waiting = computed(() => this.orders()
    .filter((order) => order.status !== 'DONE')
    .sort((a, b) => Number(b.status === 'IN_PROGRESS') - Number(a.status === 'IN_PROGRESS') || a.id - b.id));

  async open(username: string): Promise<void> {
    await this.enter(username);
    let timer: ReturnType<typeof setTimeout> | undefined;
    // Várias mudanças seguidas viram uma busca só.
    listen(() => { clearTimeout(timer); timer = setTimeout(() => this.refresh(), 60); });
  }

  /** Passa um crachá no leitor. Os de exemplo usam a mesma senha. */
  async enter(username: string): Promise<boolean> {
    const badge = await this.ask(this.http.post<Badge>('/auth/login', { username, password: 'password' }));
    if (!badge) return false;
    this.session.badge.set(badge);
    await this.refresh();
    return true;
  }

  async refresh(): Promise<void> {
    const all = await this.ask(forkJoin({
      parts: this.http.get<Part[]>('/parts'),
      orders: this.http.get<ServiceOrder[]>('/service-orders'),
      withdrawals: this.http.get<Withdrawal[]>('/withdrawals'),
      fleet: this.http.get<FleetCar[]>('/fleet'),
    }));
    if (!all) return;
    this.parts.set(all.parts);
    this.orders.set(all.orders);
    this.withdrawals.set(all.withdrawals);
    this.fleet.set(all.fleet);
    this.ready.set(true);
  }

  async start(order: ServiceOrder): Promise<boolean> {
    return this.act(`/service-orders/${order.id}/start`, null, `${capital(theCar(order.carName))} está no elevador.`);
  }

  async finish(order: ServiceOrder): Promise<boolean> {
    const next = km(order.odometerKm + 10_000);
    return this.act(`/service-orders/${order.id}/finish`, null, `Revisão ${ofTheCar(order.carName)} pronta. A próxima é aos ${next}.`);
  }

  async restock(part: Part, quantity: number): Promise<boolean> {
    return this.act(`/parts/${part.id}/restock`, { quantity }, `Gaveta ${part.shelf} reposta: ${part.name}, mais ${quantity}. A Loja já vai saber.`);
  }

  private async act(path: string, body: unknown, done: string): Promise<boolean> {
    const answer = await this.ask(this.http.post(path, body));
    if (!answer) return false;
    this.notice.set({ text: done, tone: 'good' });
    await this.refresh();
    return true;
  }

  /** Faz o pedido e transforma o erro em frase. Devolve undefined quando não deu certo. */
  private async ask<T>(request: Parameters<typeof firstValueFrom<T>>[0]): Promise<T | undefined> {
    try {
      return await firstValueFrom(request);
    } catch (failure) {
      const { status, error } = failure as HttpErrorResponse;
      const text = status === 503
        ? 'A Oficina está desligada na central da coruja. Ligue por lá para continuar.'
        : error?.message ?? 'A Oficina não respondeu. Espere um pouco e tente de novo.';
      this.notice.set({ text, tone: 'bad' });
      return undefined;
    }
  }
}
