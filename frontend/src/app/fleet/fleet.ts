import { Component, computed, inject } from '@angular/core';
import type { FleetCar } from '../core/models';
import { carName, km } from '../core/text';
import { Workshop } from '../core/workshop';

const CELL_KM = 1000;

/** Quanto falta para cada carro parar. Cada luz vale 1.000 km. */
@Component({
  selector: 'app-fleet',
  template: `
    <h2 class="subtitulo">Quem para primeiro</h2>
    <p>Cada luz vale 1.000 km. Quando a última apaga, o próximo aluguel que terminar abre uma revisão.</p>
    <ol>
      @for (car of cars(); track car.licensePlateId) {
        <li [class.low]="car.cells <= 2">
          <span class="cells" aria-hidden="true">
            @for (cell of ten; track cell) { <i [class.on]="cell < car.cells"></i> }
          </span>
          <strong>{{ car.name }}</strong>
          <span>{{ car.left > 0 ? text.km(car.left) : 'agora' }}</span>
        </li>
      }
    </ol>
  `,
  styleUrl: './fleet.css',
})
export class Fleet {
  private readonly workshop = inject(Workshop);
  protected readonly text = { km };
  protected readonly ten = [9, 8, 7, 6, 5, 4, 3, 2, 1, 0];
  protected readonly cars = computed(() => this.workshop.fleet()
    .map((car: FleetCar) => {
      const left = car.nextAtKm - car.odometerKm;
      return { ...car, name: carName(car.carName), left, cells: Math.max(0, Math.min(10, Math.ceil(left / CELL_KM))) };
    })
    .sort((a, b) => a.left - b.left));
}
