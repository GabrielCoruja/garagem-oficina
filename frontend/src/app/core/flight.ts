/** Leva a imagem de um elemento até outro, em arco. Usado quando a peça sai da gaveta e vai para o carro. */
export async function fly(from: string, to: string, picture: string): Promise<void> {
  const start = document.querySelector(from)?.getBoundingClientRect();
  const end = document.querySelector(to)?.getBoundingClientRect();
  if (!start || !end || !Element.prototype.animate || matchMedia('(prefers-reduced-motion: reduce)').matches) return;

  const image = Object.assign(new Image(), { src: picture, alt: '' });
  Object.assign(image.style, { position: 'fixed', left: '0', top: '0', width: '84px', height: '84px', zIndex: '80', pointerEvents: 'none' });
  document.body.append(image);
  const center = (box: DOMRect) => [box.left + box.width / 2 - 42, box.top + box.height / 2 - 42];
  const [x0, y0] = center(start);
  const [x1, y1] = center(end);
  const frames = Array.from({ length: 13 }, (_, i) => {
    const t = i / 12;
    const y = y0 + (y1 - y0) * t - Math.sin(t * Math.PI) * 120;
    return { transform: `translate(${x0 + (x1 - x0) * t}px, ${y}px) rotate(${t * 200}deg) scale(${1 + Math.sin(t * Math.PI) * 0.5 - t * 0.55})` };
  });
  await image.animate(frames, { duration: 760, easing: 'ease-in-out' }).finished.catch(() => undefined);
  image.remove();
}
