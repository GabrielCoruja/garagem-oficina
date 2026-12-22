package com.gabriel.workshop.controller.dto.withdrawal;

import com.gabriel.workshop.entity.PartLine;
import com.gabriel.workshop.entity.StockWithdrawal;
import com.gabriel.workshop.entity.WithdrawalReason;
import com.gabriel.workshop.entity.WithdrawalStatus;
import java.time.Instant;
import java.util.List;

/**
 * Retirada como aparece na tela.
 *
 * @param id        número
 * @param reason    motivo
 * @param reference número do pedido ou da revisão
 * @param status    situação
 * @param createdAt quando saiu
 * @param items     peças
 */
public record WithdrawalDto(Long id, WithdrawalReason reason, String reference,
    WithdrawalStatus status, Instant createdAt, List<PartLine> items) {

  /**
   * Converte a retirada.
   *
   * @param withdrawal retirada gravada
   * @return a resposta
   */
  public static WithdrawalDto fromEntity(StockWithdrawal withdrawal) {
    return new WithdrawalDto(withdrawal.getId(), withdrawal.getReason(),
        withdrawal.getReference(), withdrawal.getStatus(), withdrawal.getCreatedAt(),
        List.copyOf(withdrawal.getItems()));
  }
}
