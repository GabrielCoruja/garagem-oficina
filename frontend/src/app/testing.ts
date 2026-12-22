import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { badgeInterceptor } from './core/badge.interceptor';
import type { Part, ServiceOrder } from './core/models';
import { Workshop } from './core/workshop';

export const pads: Part = { id: 5, sku: 'BRK-PAD', name: 'Jogo de pastilhas', category: 'freios', shelf: 'B1', priceCents: 21_990, stock: 6, minimumStock: 4 };
export const filter: Part = { id: 8, sku: 'CAB-FLT', name: 'Filtro de cabine', category: 'revisao', shelf: 'B4', priceCents: 4_590, stock: 3, minimumStock: 4 };
export const motor: Part = { id: 2, sku: 'MOT-120', name: 'Motor elétrico 120 cv', category: 'eletrica', shelf: 'A2', priceCents: 1_290_000, stock: 0, minimumStock: 1 };

export const kombi: ServiceOrder = {
  id: 2, licensePlateId: 'STU-5678', carName: 'Kombi', odometerKm: 150_240, status: 'OPEN',
  openedAt: new Date(Date.now() - 3_600_000).toISOString(), startedAt: null, finishedAt: null, mechanic: null,
  parts: [{ sku: 'BRK-PAD', name: 'Jogo de pastilhas', quantity: 1 }, { sku: 'CAB-FLT', name: 'Filtro de cabine', quantity: 1 }],
};

/** Prepara a API de mentira. `answer` responde às quatro buscas que a tela faz a cada mudança. */
export function setup() {
  TestBed.configureTestingModule({
    providers: [provideZonelessChangeDetection(), provideHttpClient(withInterceptors([badgeInterceptor])), provideHttpClientTesting()],
  });
  const http = TestBed.inject(HttpTestingController);
  const workshop = TestBed.inject(Workshop);
  const settle = () => new Promise((resolve) => { setTimeout(resolve); });
  const answer = async (parts: Part[], orders: ServiceOrder[] = []) => {
    http.expectOne('/parts').flush(parts);
    http.expectOne('/service-orders').flush(orders);
    http.expectOne('/withdrawals').flush([]);
    http.expectOne('/fleet').flush([]);
    await settle();
  };
  const load = async (parts: Part[], orders: ServiceOrder[] = []) => {
    const done = workshop.refresh();
    await answer(parts, orders);
    await done;
  };
  return { http, workshop, settle, answer, load };
}
