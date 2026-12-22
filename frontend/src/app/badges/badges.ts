import { Component, inject, signal } from '@angular/core';
import type { Role } from '../core/models';
import { Workshop } from '../core/workshop';

/** Leitor de crachás: cada perfil libera uma parte da oficina, e quem decide é a API. */
@Component({
  selector: 'app-badges',
  template: `
    <div class="reader tela">
      <p id="reader-title">Quem está com o crachá</p>
      <ul>
        @for (person of people; track person.username) {
          <li>
            <button type="button" [attr.aria-pressed]="workshop.badge()?.username === person.username" [disabled]="reading() !== null" (click)="pass(person.username)">
              <strong>{{ person.name }}</strong><span>{{ roles[person.role] }}</span>
            </button>
          </li>
        }
      </ul>
      <p class="reader__line" role="status">{{ line() }}</p>
    </div>
  `,
  styleUrl: './badges.css',
})
export class Badges {
  protected readonly workshop = inject(Workshop);
  protected readonly reading = signal<string | null>(null);
  protected readonly people: { username: string; name: string; role: Role }[] = [
    { username: 'ana', name: 'Ana', role: 'MANAGER' },
    { username: 'beto', name: 'Beto', role: 'USER' },
    { username: 'coruja', name: 'Coruja', role: 'ADMIN' },
  ];
  protected readonly roles: Record<Role, string> = { MANAGER: 'chefe', USER: 'aprendiz', ADMIN: 'administração' };
  private readonly opens: Record<Role, string> = {
    MANAGER: 'Este crachá revisa carros e repõe peças.',
    USER: 'Este crachá só consulta. Tente repor uma gaveta e veja a porta fechar.',
    ADMIN: 'Este crachá abre tudo, inclusive o cadastro de pessoas.',
  };

  protected line(): string {
    if (this.reading()) return 'Lendo o crachá.';
    const badge = this.workshop.badge();
    return badge ? this.opens[badge.role] : 'Passe um crachá para entrar.';
  }

  protected async pass(username: string): Promise<void> {
    this.reading.set(username);
    await this.workshop.enter(username);
    this.reading.set(null);
  }
}
