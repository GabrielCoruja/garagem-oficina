// O jsdom não tem matchMedia. Nos testes as animações ficam desligadas e o estado final vale na hora.
window.matchMedia = ((query: string) => ({ matches: query.includes('reduced-motion'), addEventListener: () => undefined, removeEventListener: () => undefined })) as unknown as typeof window.matchMedia;
