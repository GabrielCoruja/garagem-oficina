package com.gabriel.workshop.service;

import com.gabriel.workshop.entity.StockWithdrawal;
import java.util.List;

/**
 * Resultado de uma tentativa de tirar peças: ou saiu tudo, ou não saiu nada e sabemos o que falta.
 *
 * @param withdrawal a retirada registrada, ou nulo quando faltou peça
 * @param missing    o que faltou, vazio quando deu certo
 */
public record WithdrawalResult(StockWithdrawal withdrawal, List<MissingPart> missing) {

  /**
   * Diz se faltou peça.
   *
   * @return verdadeiro quando nada saiu da gaveta
   */
  public boolean refused() {
    return !missing.isEmpty();
  }
}
