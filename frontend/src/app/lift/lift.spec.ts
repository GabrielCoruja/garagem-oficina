import { TestBed } from '@angular/core/testing';
import { filter, kombi, pads, setup } from '../testing';
import { Lift } from './lift';

describe('elevador', () => {
  it('sobe o carro, exige as peças trocadas e só então libera', async () => {
    const tools = setup();
    const fixture = TestBed.createComponent(Lift);
    const page: HTMLElement = fixture.nativeElement;
    const button = (text: string | RegExp) => [...page.querySelectorAll('button')].find((item) => item.textContent.trim().match(text))!;
    await tools.load([pads, filter], [kombi]);
    await fixture.whenStable();
    expect(page.textContent).toContain('Esta revisão troca 1 jogo de pastilhas e 1 filtro de cabine.');

    button('Subir o carro').click();
    tools.http.expectOne('/service-orders/2/start').flush({});
    await tools.settle();
    await tools.answer([pads, filter], [{ ...kombi, status: 'IN_PROGRESS' }]);
    await fixture.whenStable();
    expect(button('Troque as três peças').disabled).toBe(true);

    button(/^Jogo de pastilhas/).click();
    button(/^Filtro de cabine/).click();
    await fixture.whenStable();
    button('Liberar o carro').click();
    tools.http.expectOne('/service-orders/2/finish').flush({});
    await tools.settle();
    await tools.answer([pads, filter], [{ ...kombi, status: 'DONE' }]);
    await fixture.whenStable();
    expect(page.textContent).toContain('voltando para a Locadora');
    expect(tools.workshop.notice()?.text).toBe('Revisão da Kombi pronta. A próxima é aos 160.240 km.');
  });

  it('sem carro na fila, ensina como trazer um', async () => {
    const tools = setup();
    const fixture = TestBed.createComponent(Lift);
    await tools.load([pads]);
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Elevador livre');
  });
});
