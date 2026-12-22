package com.gabriel.workshop.messaging;

import com.gabriel.workshop.service.MissingPart;
import com.gabriel.workshop.service.PartRequest;
import java.time.Instant;
import java.util.List;

/**
 * Conteúdo das mensagens que a Oficina lê e publica. O contrato completo está no repositório
 * garagem-central, em contratos/eventos.schema.json.
 */
public final class WorkshopEvents {

  private WorkshopEvents() {
  }

  // ---------- Lidas ----------

  /**
   * A Loja recebeu um pedido (order.created).
   *
   * @param orderId número do pedido
   * @param items   peças pedidas
   */
  public record OrderCreated(String orderId, List<PartRequest> items) {

  }

  /**
   * O pedido foi cancelado (order.cancelled).
   *
   * @param orderId número do pedido
   * @param reason  motivo
   */
  public record OrderCancelled(String orderId, String reason) {

  }

  /**
   * Um carro voltou para a Locadora (rental.finished).
   *
   * @param licensePlateId placa
   * @param carName        nome do carro
   * @param distanceKm     quanto rodou neste aluguel
   * @param odometerKm     quilometragem total
   */
  public record RentalFinished(String licensePlateId, String carName, int distanceKm,
      int odometerKm) {

  }

  // ---------- Publicadas ----------

  /**
   * A revisão abriu (maintenance.opened).
   *
   * @param serviceOrderId número da revisão
   * @param licensePlateId placa
   * @param carName        nome do carro
   * @param odometerKm     quilometragem
   */
  public record MaintenanceOpened(Long serviceOrderId, String licensePlateId, String carName,
      int odometerKm) {

  }

  /**
   * A revisão terminou (maintenance.finished).
   *
   * @param serviceOrderId número da revisão
   * @param licensePlateId placa
   * @param odometerKm     quilometragem na revisão
   * @param nextAtKm       quilometragem da próxima
   * @param finishedAt     quando terminou
   */
  public record MaintenanceFinished(Long serviceOrderId, String licensePlateId, int odometerKm,
      int nextAtKm, Instant finishedAt) {

  }

  /**
   * As peças do pedido foram separadas (stock.reserved).
   *
   * @param orderId número do pedido
   * @param items   peças separadas
   */
  public record StockReserved(String orderId, List<PartRequest> items) {

  }

  /**
   * Faltou peça para o pedido (stock.rejected).
   *
   * @param orderId número do pedido
   * @param missing o que faltou
   */
  public record StockRejected(String orderId, List<MissingPart> missing) {

  }

  /**
   * O estoque mudou (stock.changed).
   *
   * @param items quanto sobrou de cada peça
   */
  public record StockChanged(List<StockLevel> items) {

  }

  /**
   * Quantidade disponível de uma peça.
   *
   * @param sku       código
   * @param available quantas existem
   */
  public record StockLevel(String sku, int available) {

  }
}
