import { Component, CUSTOM_ELEMENTS_SCHEMA, effect, inject } from '@angular/core';
import { Badges } from './badges/badges';
import { isDare } from './core/transport';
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
  protected readonly isDare = isDare;

  constructor() {
    // O desafio do portfólio começa com o crachá do aprendiz, que só consulta.
    this.workshop.open(isDare ? 'beto' : 'ana');

    // Endereço com #gavetas abre direto no estoque. A página lado a lado da central usa isso.
    const arrival = effect(() => {
      if (!this.workshop.ready()) return;
      arrival.destroy();
      setTimeout(() => document.getElementById(location.hash.slice(1))?.scrollIntoView());
    });
  }
}
