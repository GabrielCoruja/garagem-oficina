package com.gabriel.workshop.controller.dto.order;

import com.gabriel.workshop.entity.PartLine;
import com.gabriel.workshop.entity.ServiceOrder;
import com.gabriel.workshop.entity.ServiceOrderStatus;
import java.time.Instant;
import java.util.List;

/**
 * Revisão como aparece na tela.
 *
 * @param id             número
 * @param licensePlateId placa
 * @param carName        nome do carro
 * @param odometerKm     quilometragem na chegada
 * @param status         etapa
 * @param openedAt       quando chegou
 * @param startedAt      quando subiu no elevador
 * @param finishedAt     quando terminou
 * @param mechanic       quem assumiu
 * @param parts          peças que a revisão gasta
 */
public record ServiceOrderDto(Long id, String licensePlateId, String carName, int odometerKm,
    ServiceOrderStatus status, Instant openedAt, Instant startedAt, Instant finishedAt,
    String mechanic, List<PartLine> parts) {

  /**
   * Converte a revisão.
   *
   * @param order revisão gravada
   * @return a resposta
   */
  public static ServiceOrderDto fromEntity(ServiceOrder order) {
    return new ServiceOrderDto(order.getId(), order.getLicensePlateId(), order.getCarName(),
        order.getOdometerKm(), order.getStatus(), order.getOpenedAt(), order.getStartedAt(),
        order.getFinishedAt(), order.getMechanic(), List.copyOf(order.getParts()));
  }
}
