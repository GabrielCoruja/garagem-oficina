package com.gabriel.workshop.security;

/**
 * Perfis, do que libera mais ao que libera menos.
 */
public enum Role {
  /** Administração: tudo, inclusive pessoas. */
  ADMIN,
  /** Chefia da oficina: revisões e estoque. */
  MANAGER,
  /** Aprendiz: só consulta. */
  USER
}
