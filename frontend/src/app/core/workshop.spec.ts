import { filter, kombi, pads, setup } from '../testing';

describe('estado da oficina', () => {
  it('guarda o crachá e o coloca em cada pedido', async () => {
    const { http, workshop, settle } = setup();
    const entering = workshop.enter('ana');
    const login = http.expectOne('/auth/login');
    expect(login.request.body).toEqual({ username: 'ana', password: 'password' });
    login.flush({ token: 'abc', username: 'ana', role: 'MANAGER' });
    await settle();

    const parts = http.expectOne('/parts');
    expect(parts.request.headers.get('Authorization')).toBe('Bearer abc');
    parts.flush([pads]);
    for (const path of ['/service-orders', '/withdrawals', '/fleet']) http.expectOne(path).flush([]);
    expect(await entering).toBe(true);
    expect(workshop.badge()?.role).toBe('MANAGER');
  });

  it('põe na frente o carro que já está no elevador', async () => {
    const { workshop, load } = setup();
    const opala = { ...kombi, id: 3, carName: 'Opala', status: 'IN_PROGRESS' as const };
    await load([pads], [{ ...kombi, id: 1, status: 'DONE' }, kombi, opala]);
    expect(workshop.waiting().map((order) => order.carName)).toEqual(['Opala', 'Kombi']);
  });

  it('mostra a frase da API quando o crachá não libera', async () => {
    const { http, workshop, load } = setup();
    await load([filter]);
    const restocking = workshop.restock(filter, 5);
    http.expectOne('/parts/8/restock').flush({ message: 'Seu crachá não libera esta ação' }, { status: 403, statusText: 'Forbidden' });
    expect(await restocking).toBe(false);
    expect(workshop.notice()).toEqual({ text: 'Seu crachá não libera esta ação', tone: 'bad' });
  });

  it('explica quando a Oficina foi desligada', async () => {
    const { http, workshop } = setup();
    const refreshing = workshop.refresh();
    http.match(() => true).forEach((request) => { if (!request.cancelled) request.flush(null, { status: 503, statusText: 'Service Unavailable' }); });
    await refreshing;
    expect(workshop.notice()?.text).toMatch(/desligada na central/);
  });
});
