import { Component, computed, effect, type ElementRef, inject, signal, untracked, viewChild } from '@angular/core';
import { fly } from '../core/flight';
import type { PartLine, ServiceOrder } from '../core/models';
import { carName, digits, inner, km, ofTheCar, partLabel, plate, since } from '../core/text';
import { partPicture, systemUrl } from '../core/transport';
import { Workshop } from '../core/workshop';
import { CarSide } from './car-side';

const [DOWN, UP] = [506, 318]; // altura da plataforma
const ARM = 392; // comprimento de cada braço da tesoura
const BASE = 536;
const LIFT_MS = 1500;
const [SCENE_WIDTH, SCENE_HEIGHT] = [760, 600];
const CAR_HEIGHT = 212; // do teto à plataforma, com uma folga

/** O elevador: o carro sobe, recebe as peças e volta para a Locadora. */
@Component({
  selector: 'app-lift',
  imports: [CarSide],
  templateUrl: './lift.html',
  styleUrl: './lift.css',
})
export class Lift {
  protected readonly workshop = inject(Workshop);
  protected readonly text = { carName, digits, km, ofTheCar, plate, since, partLabel, partPicture };
  protected readonly rentalUrl = systemUrl('rental', 'garagem-locadora');

  /** Carro que está na cena. Continua aqui enquanto sai de ré, mesmo depois de a revisão terminar. */
  protected readonly order = signal<ServiceOrder | null>(null);
  protected readonly place = signal<'outside' | 'inside'>('outside');
  protected readonly installed = signal<ReadonlySet<string>>(new Set());
  protected readonly busy = signal(false);
  protected readonly height = signal(DOWN);
  private readonly scene = viewChild<ElementRef<HTMLElement>>('scene');
  private leaving = false;

  protected readonly raised = computed(() => this.order()?.status === 'IN_PROGRESS');
  protected readonly queue = computed(() => this.workshop.waiting().filter((item) => item.id !== this.order()?.id));
  protected readonly allInstalled = computed(() => this.order()?.parts.every((part) => this.installed().has(part.sku)) ?? false);

  protected readonly kitText = computed(() => new Intl.ListFormat('pt-BR')
    .format(this.order()?.parts.map((part) => `${part.quantity} ${inner(part.name)}`) ?? []));

  /** Braços da tesoura para a altura atual: o comprimento não muda, só o ângulo. */
  protected readonly arms = computed(() => {
    const rise = BASE - this.height() - 18;
    const half = Math.sqrt(ARM ** 2 - rise ** 2) / 2;
    const [left, right, top] = [380 - half, 380 + half, this.height() + 18];
    return { left, right, top, first: `M${left} ${BASE}L${right} ${top}`, second: `M${right} ${BASE}L${left} ${top}` };
  });

  constructor() {
    // Traz para a cena o carro da vez e acompanha as mudanças dele, inclusive as feitas em outra aba.
    effect(() => {
      const waiting = this.workshop.waiting();
      untracked(() => this.follow(waiting));
    });
    effect(() => {
      const raised = this.raised();
      untracked(() => this.moveTo(raised ? this.highest() : DOWN));
    });
  }

  protected async lift(order: ServiceOrder): Promise<void> {
    this.busy.set(true);
    await this.workshop.start(order);
    this.busy.set(false);
  }

  protected async install(part: PartLine): Promise<void> {
    if (this.installed().has(part.sku)) return;
    this.installed.update((all) => new Set(all).add(part.sku));
    await fly(`[data-drawer="${part.sku}"] img`, '[data-car]', partPicture(part.sku));
  }

  protected async release(order: ServiceOrder): Promise<void> {
    this.busy.set(true);
    await this.workshop.finish(order);
    this.busy.set(false);
  }

  private follow(waiting: ServiceOrder[]): void {
    const current = this.order();
    if (!current) {
      const [next] = waiting;
      if (next) this.enter(next);
      return;
    }
    const updated = waiting.find((item) => item.id === current.id);
    if (updated) this.order.set(updated);
    else if (!this.leaving) this.leave(current);
  }

  private enter(order: ServiceOrder): void {
    this.installed.set(new Set());
    this.order.set(order);
    // Um quadro fora da cena, para a entrada ter de onde partir
    requestAnimationFrame(() => requestAnimationFrame(() => this.place.set('inside')));
  }

  /** A revisão terminou: desce, sai de ré e chama o próximo da fila. */
  private leave(order: ServiceOrder): void {
    this.leaving = true;
    this.order.set({ ...order, status: 'DONE' });
    setTimeout(() => this.place.set('outside'), LIFT_MS + 100);
    setTimeout(() => {
      this.leaving = false;
      this.order.set(null);
      this.follow(this.workshop.waiting());
    }, LIFT_MS + 1900);
  }

  /** Em telas baixas o alto da cena fica fora do quadro, então o carro sobe só até onde aparece. */
  private highest(): number {
    const { width, height } = this.scene()?.nativeElement.getBoundingClientRect() ?? { width: 0, height: 0 };
    if (!width) return UP;
    const visibleTop = SCENE_HEIGHT - (height / width) * SCENE_WIDTH;
    return Math.max(UP, visibleTop + CAR_HEIGHT);
  }

  private moveTo(target: number): void {
    const from = this.height();
    if (from === target) return;
    if (matchMedia('(prefers-reduced-motion: reduce)').matches) { this.height.set(target); return; }
    const begin = performance.now();
    const step = (now: number) => {
      const t = Math.min(1, (now - begin) / LIFT_MS);
      this.height.set(from + (target - from) * (t < 0.5 ? 2 * t * t : 1 - 2 * (1 - t) ** 2));
      if (t < 1) requestAnimationFrame(step);
    };
    requestAnimationFrame(step);
  }
}
