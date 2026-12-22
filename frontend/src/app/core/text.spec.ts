import { looksOf, outline, SHAPES } from '../lift/car-shapes';
import { capital, inner, km, ofTheCar, partLabel, price, since, theCar } from './text';

describe('textos da oficina', () => {
  it('fala dos carros como a gente fala', () => {
    expect([theCar('Kombi'), ofTheCar('Opala'), capital(theCar('Brasilia'))]).toEqual(['a Kombi', 'do Opala', 'A Brasília']);
  });

  it('escreve números, preços e tempo em português', () => {
    expect(km(150240)).toBe('150.240 km');
    expect(price(1_290_000)).toBe('R$ 12.900,00');
    const now = Date.now();
    expect(since(new Date(now - 27 * 3_600_000).toISOString(), now)).toBe('há 27 h');
  });

  it('não separa a medida do número nem estraga as siglas', () => {
    expect(partLabel('Fluido de arrefecimento 1 L')).toBe('Fluido de arrefecimento 1\u00a0L');
    expect(partLabel('Módulo de bateria 5 kWh')).toBe('Módulo de bateria 5\u00a0kWh');
    expect(inner('Farol redondo de LED')).toBe('farol redondo de LED');
  });
});

describe('desenho dos carros', () => {
  it('toda carroceria tem dois para-lamas e fecha o contorno', () => {
    for (const shape of Object.values(SHAPES)) {
      const path = outline(shape);
      expect(path.match(/A47 47/g)).toHaveLength(2);
      expect(path.endsWith('Z')).toBe(true);
    }
  });

  it('conhece a frota e tem um desenho para carro novo', () => {
    expect(looksOf('Kombi')).toEqual({ kind: 'van', color: 'red' });
    expect(looksOf('Gol')).toEqual({ kind: 'sedan', color: 'gray' });
  });
});
