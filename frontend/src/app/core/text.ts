/** Como a gente fala: a Kombi e a Brasília, o Fusca e o Opala. */
const FEMININE = new Set(['Kombi', 'Brasilia']);
const SPELLING: Record<string, string> = { Brasilia: 'Brasília' };
const number = new Intl.NumberFormat('pt-BR');
const money = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

export const km = (value: number) => `${number.format(value)} km`;
export const price = (cents: number) => money.format(cents / 100).replace(/\u00a0/g, ' ');
export const carName = (name: string) => SPELLING[name] ?? name;
export const theCar = (name: string) => `${FEMININE.has(name) ? 'a' : 'o'} ${carName(name)}`;
export const ofTheCar = (name: string) => `${FEMININE.has(name) ? 'da' : 'do'} ${carName(name)}`;
export const capital = (text: string) => text.charAt(0).toUpperCase() + text.slice(1);
/** Não deixa a medida cair sozinha na linha de baixo: "1 L", "5 kWh". */
export const partLabel = (name: string) => name.replace(/ (?=(L|m|cv|kWh|\d+)$)/g, '\u00a0').replace(/(\d) (?=(L|m|cv|kWh)$)/, '$1\u00a0');
/** Nome de peça no meio da frase: só a primeira letra diminui, para não estragar siglas e unidades. */
export const inner = (name: string) => name.charAt(0).toLowerCase() + name.slice(1);
export const plate = (id: string) => id.replace('-', ' ');
export const digits = (value: number, size: number) => String(value).padStart(size, '0');

/** "há 2 dias", "há 5 h", "há 12 min", "agora" */
export function since(iso: string, now = Date.now()): string {
  const minutes = Math.max(0, Math.round((now - Date.parse(iso)) / 60_000));
  if (minutes < 1) return 'agora';
  if (minutes < 60) return `há ${minutes} min`;
  const hours = Math.round(minutes / 60);
  return hours < 36 ? `há ${hours} h` : `há ${Math.round(hours / 24)} dias`;
}
