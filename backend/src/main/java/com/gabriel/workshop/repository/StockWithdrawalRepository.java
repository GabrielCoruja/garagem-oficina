package com.gabriel.workshop.repository;

import com.gabriel.workshop.entity.StockWithdrawal;
import com.gabriel.workshop.entity.WithdrawalReason;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso às retiradas de estoque.
 */
public interface StockWithdrawalRepository extends JpaRepository<StockWithdrawal, Long> {

  /**
   * Procura a retirada de um pedido ou de uma revisão.
   *
   * @param reason    motivo
   * @param reference número do pedido ou da revisão
   * @return a retirada, se existir
   */
  Optional<StockWithdrawal> findByReasonAndReference(WithdrawalReason reason, String reference);

  /**
   * Últimas retiradas.
   *
   * @return até 40 registros, do mais novo ao mais antigo
   */
  List<StockWithdrawal> findTop40ByOrderByIdDesc();
}
