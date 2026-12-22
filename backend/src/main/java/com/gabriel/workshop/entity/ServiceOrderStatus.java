package com.gabriel.workshop.entity;

/**
 * Etapas de uma revisão.
 */
public enum ServiceOrderStatus {
  /** O carro chegou e espera alguém. */
  OPEN,
  /** O carro está no elevador. */
  IN_PROGRESS,
  /** O carro voltou para a frota. */
  DONE
}
