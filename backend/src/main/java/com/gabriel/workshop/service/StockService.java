package com.gabriel.workshop.service;

import com.gabriel.workshop.entity.Part;
import com.gabriel.workshop.entity.PartLine;
import com.gabriel.workshop.entity.StockWithdrawal;
import com.gabriel.workshop.entity.WithdrawalReason;
import com.gabriel.workshop.entity.WithdrawalStatus;
import com.gabriel.workshop.exception.MissingPartsException;
import com.gabriel.workshop.messaging.Outbox;
import com.gabriel.workshop.messaging.WorkshopEvents.StockChanged;
import com.gabriel.workshop.messaging.WorkshopEvents.StockLevel;
import com.gabriel.workshop.messaging.WorkshopEvents.StockRejected;
import com.gabriel.workshop.messaging.WorkshopEvents.StockReserved;
import com.gabriel.workshop.repository.PartRepository;
import com.gabriel.workshop.repository.StockWithdrawalRepository;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Entrada e saída de peças. Toda mudança avisa a Loja, na mesma transação.
 */
@Service
public class StockService {

  private final PartRepository parts;
  private final StockWithdrawalRepository withdrawals;
  private final Outbox outbox;

  /**
   * Monta o serviço.
   *
   * @param parts       peças
   * @param withdrawals retiradas
   * @param outbox      caixa de saída das mensagens
   */
  public StockService(PartRepository parts, StockWithdrawalRepository withdrawals, Outbox outbox) {
    this.parts = parts;
    this.withdrawals = withdrawals;
    this.outbox = outbox;
  }

  /**
   * Últimas retiradas.
   *
   * @return do mais novo ao mais antigo
   */
  @Transactional(readOnly = true)
  public List<StockWithdrawal> recentWithdrawals() {
    return withdrawals.findTop40ByOrderByIdDesc();
  }

  /**
   * Separa as peças de um pedido da Loja e responde se deu certo. Repetir o mesmo pedido não
   * tira peças de novo.
   *
   * @param orderId número do pedido
   * @param items   o que foi pedido
   */
  @Transactional
  public void reserveForOrder(String orderId, List<PartRequest> items) {
    if (withdrawals.findByReasonAndReference(WithdrawalReason.ORDER, orderId).isPresent()) {
      return;
    }
    WithdrawalResult result = withdraw(WithdrawalReason.ORDER, orderId, items);
    if (result.refused()) {
      outbox.publish("stock.rejected", new StockRejected(orderId, result.missing()));
    } else {
      outbox.publish("stock.reserved", new StockReserved(orderId, items));
    }
  }

  /**
   * Devolve à gaveta as peças de um pedido cancelado, se elas tinham saído.
   *
   * @param orderId número do pedido
   */
  @Transactional
  public void returnFromOrder(String orderId) {
    withdrawals.findByReasonAndReference(WithdrawalReason.ORDER, orderId)
        .filter(withdrawal -> withdrawal.getStatus() == WithdrawalStatus.ACTIVE)
        .ifPresent(this::giveBack);
  }

  /**
   * Venda no balcão.
   *
   * @param items peças vendidas
   * @return a retirada
   */
  @Transactional
  public StockWithdrawal sellAtCounter(List<PartRequest> items) {
    WithdrawalResult result = withdraw(WithdrawalReason.COUNTER, null, items);
    if (result.refused()) {
      throw new MissingPartsException("Não há peças suficientes", result.missing());
    }
    return result.withdrawal();
  }

  /**
   * Tira as peças da gaveta, todas ou nenhuma. As linhas ficam presas até o fim da transação:
   * dois pedidos ao mesmo tempo não levam a mesma peça.
   *
   * @param reason    motivo
   * @param reference número do pedido ou da revisão
   * @param items     o que sai
   * @return a retirada, ou o que faltou
   */
  @Transactional
  public WithdrawalResult withdraw(WithdrawalReason reason, String reference,
      List<PartRequest> items) {
    Map<String, Integer> wanted = totalBySku(items);
    Map<String, Part> found = parts.findBySkuInOrderBySku(wanted.keySet()).stream()
        .collect(Collectors.toMap(Part::getSku, Function.identity()));

    List<MissingPart> missing = wanted.entrySet().stream()
        .map(item -> new MissingPart(item.getKey(), item.getValue(),
            found.containsKey(item.getKey()) ? found.get(item.getKey()).getStock() : 0))
        .filter(item -> item.requested() > item.available())
        .toList();
    if (!missing.isEmpty()) {
      return new WithdrawalResult(null, missing);
    }

    wanted.forEach((sku, quantity) -> found.get(sku).take(quantity));
    List<PartLine> lines = wanted.entrySet().stream()
        .map(item -> new PartLine(item.getKey(), found.get(item.getKey()).getName(),
            item.getValue()))
        .toList();
    StockWithdrawal saved = withdrawals.save(new StockWithdrawal(reason, reference, lines));
    announce(found.values());
    return new WithdrawalResult(saved, List.of());
  }

  /**
   * Avisa a Loja de quanto sobrou de cada peça.
   *
   * @param changed peças que mudaram
   */
  public void announce(Collection<Part> changed) {
    List<StockLevel> levels = changed.stream()
        .map(part -> new StockLevel(part.getSku(), part.getStock()))
        .toList();
    outbox.publish("stock.changed", new StockChanged(levels));
  }

  private void giveBack(StockWithdrawal withdrawal) {
    Map<String, Integer> returned = withdrawal.getItems().stream()
        .collect(Collectors.toMap(PartLine::sku, PartLine::quantity, Integer::sum));
    List<Part> found = parts.findBySkuInOrderBySku(returned.keySet());
    found.forEach(part -> part.add(returned.get(part.getSku())));
    withdrawal.giveBack();
    announce(found);
  }

  private static Map<String, Integer> totalBySku(List<PartRequest> items) {
    if (items == null || items.isEmpty()) {
      throw new IllegalArgumentException("Pedido sem itens");
    }
    if (items.stream().anyMatch(item -> item.sku() == null || item.quantity() < 1)) {
      throw new IllegalArgumentException("Item sem código ou sem quantidade");
    }
    return items.stream().collect(Collectors.toMap(
        PartRequest::sku, PartRequest::quantity, Integer::sum, TreeMap::new));
  }
}
