import { TestBed } from '@angular/core/testing';
import { filter, motor, pads, setup } from '../testing';
import { Drawers } from './drawers';

async function open() {
  const tools = setup();
  const fixture = TestBed.createComponent(Drawers);
  await tools.load([motor, pads, filter]);
  await fixture.whenStable();
  const page: HTMLElement = fixture.nativeElement;
  const drawer = (sku: string) => page.querySelector<HTMLButtonElement>(`[data-drawer="${sku}"]`)!;
  const button = (text: string) => [...page.querySelectorAll('button')].find((item) => item.textContent.trim() === text)!;
  return { ...tools, fixture, page, drawer, button };
}

describe('gaveteiro', () => {
  it('acende cada gaveta conforme o estoque', async () => {
    const { drawer } = await open();
    expect(drawer('BRK-PAD').className).toContain('drawer--fine');
    expect(drawer('CAB-FLT').className).toContain('drawer--low');
    expect(drawer('MOT-120').className).toContain('drawer--empty');
    expect(drawer('BRK-PAD').textContent).toContain('6 em estoque');
  });

  it('abre na gaveta que mais precisa e troca quando a pessoa escolhe outra', async () => {
    const { page, drawer, fixture } = await open();
    expect(page.querySelector('.tray h2')?.textContent).toContain('Motor elétrico');
    drawer('BRK-PAD').click();
    await fixture.whenStable();
    expect(page.querySelector('.tray')?.textContent).toContain('Gaveta B1, R$ 219,90 a unidade.');
    expect(drawer('BRK-PAD').getAttribute('aria-pressed')).toBe('true');
  });

  it('sacode a gaveta que o crachá não abre', async () => {
    const { http, drawer, button, fixture, settle } = await open();
    drawer('CAB-FLT').click();
    await fixture.whenStable();
    button('Repor a gaveta').click();
    http.expectOne('/parts/8/restock').flush({ message: 'Seu crachá não libera esta ação' }, { status: 403, statusText: 'Forbidden' });
    await settle();
    await fixture.whenStable();
    expect(drawer('CAB-FLT').className).toContain('drawer--locked');
    expect(drawer('MOT-120').className).not.toContain('drawer--locked');
  });

  it('repõe a quantidade escolhida e pisca a gaveta que mudou', async () => {
    const { http, drawer, button, fixture, answer, settle } = await open();
    drawer('CAB-FLT').click();
    button('+').click();
    await fixture.whenStable();
    button('Repor a gaveta').click();
    const request = http.expectOne('/parts/8/restock');
    expect(request.request.body).toEqual({ quantity: 6 });
    request.flush({ ...filter, stock: 9 });
    await settle();
    await answer([motor, pads, { ...filter, stock: 9 }]);
    await fixture.whenStable();
    expect(drawer('CAB-FLT').className).toContain('drawer--moved');
    expect(drawer('BRK-PAD').className).not.toContain('drawer--moved');
  });
});
