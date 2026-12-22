import { Component, CUSTOM_ELEMENTS_SCHEMA, effect, inject } from '@angular/core';
import { Badges } from './badges/badges';
import { Workshop } from './core/workshop';
import { Drawers } from './drawers/drawers';
import { Exits } from './exits/exits';
import { Fleet } from './fleet/fleet';
import { Lift } from './lift/lift';

@Component({
  selector: 'app-root',
  imports: [Badges, Drawers, Exits, Fleet, Lift],
  schemas: [CUSTOM_ELEMENTS_SCHEMA], // <owl-mail> vem da central
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly workshop = inject(Workshop);

  constructor() {
    this.workshop.open('ana');

    // Endereço com #gavetas abre direto no estoque. A página lado a lado da central usa isso.
    const arrival = effect(() => {
      if (!this.workshop.ready()) return;
      arrival.destroy();
      setTimeout(() => document.getElementById(location.hash.slice(1))?.scrollIntoView());
    });
  }
}
