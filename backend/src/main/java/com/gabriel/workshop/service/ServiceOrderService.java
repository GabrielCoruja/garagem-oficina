package com.gabriel.workshop.service;

import com.gabriel.workshop.entity.FleetCar;
import com.gabriel.workshop.entity.PartLine;
import com.gabriel.workshop.entity.ServiceOrder;
import com.gabriel.workshop.entity.ServiceOrderStatus;
import com.gabriel.workshop.entity.WithdrawalReason;
import com.gabriel.workshop.exception.ConflictException;
import com.gabriel.workshop.exception.MissingPartsException;
import com.gabriel.workshop.exception.NotFoundException;
import com.gabriel.workshop.messaging.Outbox;
import com.gabriel.workshop.messaging.WorkshopEvents.MaintenanceFinished;
import com.gabriel.workshop.messaging.WorkshopEvents.MaintenanceOpened;
import com.gabriel.workshop.messaging.WorkshopEvents.RentalFinished;
import com.gabriel.workshop.repository.FleetCarRepository;
import com.gabriel.workshop.repository.ServiceOrderRepository;
import com.gabriel.workshop.stream.ChangeStream;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Revisões dos carros da Locadora. A cada 10.000 km o carro para e gasta um kit de peças.
 */
@Service
public class ServiceOrderService {

  /** Peças que toda revisão gasta. */
  public static final List<PartLine> KIT = List.of(
      new PartLine("BRK-PAD", "Pastilhas de freio", 1),
      new PartLine("CLN-FLD", "Fluido de arrefecimento 1 L", 1),
      new PartLine("CAB-FLT", "Filtro de cabine", 1));

  private final ServiceOrderRepository orders;
  private final FleetCarRepository fleet;
  private final StockService stock;
  private final Outbox outbox;
  private final ChangeStream screens;

  /**
   * Monta o serviço.
   *
   * @param orders  revisões
   * @param fleet   carros da frota
   * @param stock   movimento de estoque
   * @param outbox  caixa de saída das mensagens
   * @param screens telas abertas
   */
  public ServiceOrderService(ServiceOrderRepository orders, FleetCarRepository fleet,
      StockService stock, Outbox outbox, ChangeStream screens) {
    this.orders = orders;
    this.fleet = fleet;
    this.stock = stock;
    this.outbox = outbox;
    this.screens = screens;
  }

  /**
   * Últimas revisões.
   *
   * @return da mais nova à mais antiga
   */
  @Transactional(readOnly = true)
  public List<ServiceOrder> recent() {
    return orders.findTop40ByOrderByIdDesc();
  }

  /**
   * Carros conhecidos pela Oficina.
   *
   * @return a frota
   */
  @Transactional(readOnly = true)
  public List<FleetCar> fleet() {
    return fleet.findAll();
  }

  /**
   * Um aluguel terminou: anota a quilometragem e abre a revisão se chegou a hora.
   *
   * @param rental o que a Locadora contou
   */
  @Transactional
  public void rentalFinished(RentalFinished rental) {
    FleetCar car = fleet.findById(rental.licensePlateId())
        .orElseGet(() -> fleet.save(FleetCar.firstSeen(rental.licensePlateId(), rental.carName(),
            rental.odometerKm() - rental.distanceKm())));
    car.drivenTo(rental.odometerKm());
    if (!car.needsMaintenance() || orders.existsByLicensePlateIdAndStatusNot(
        car.getLicensePlateId(), ServiceOrderStatus.DONE)) {
      return;
    }
    ServiceOrder order = orders.save(new ServiceOrder(
        car.getLicensePlateId(), car.getCarName(), car.getOdometerKm(), KIT));
    outbox.publish("maintenance.opened", new MaintenanceOpened(
        order.getId(), order.getLicensePlateId(), order.getCarName(), order.getOdometerKm()));
  }

  /**
   * Coloca o carro no elevador.
   *
   * @param id       número da revisão
   * @param mechanic quem assumiu
   * @return a revisão
   */
  @Transactional
  public ServiceOrder start(Long id, String mechanic) {
    ServiceOrder order = find(id);
    if (order.getStatus() != ServiceOrderStatus.OPEN) {
      throw new ConflictException("Esta revisão já começou");
    }
    order.start(mechanic);
    screens.changed();
    return order;
  }

  /**
   * Termina a revisão: gasta as peças e devolve o carro para a Locadora.
   *
   * @param id número da revisão
   * @return a revisão
   */
  @Transactional
  public ServiceOrder finish(Long id) {
    ServiceOrder order = find(id);
    if (order.getStatus() != ServiceOrderStatus.IN_PROGRESS) {
      throw new ConflictException(order.getStatus() == ServiceOrderStatus.DONE
          ? "Esta revisão já terminou" : "Comece a revisão antes de terminar");
    }
    takeParts(order);
    order.finish();
    FleetCar car = fleet.findById(order.getLicensePlateId()).orElseThrow();
    car.maintainedAt(order.getOdometerKm());
    outbox.publish("maintenance.finished", new MaintenanceFinished(order.getId(),
        order.getLicensePlateId(), order.getOdometerKm(), car.getNextAtKm(),
        order.getFinishedAt()));
    return order;
  }

  private void takeParts(ServiceOrder order) {
    List<PartRequest> kit = order.getParts().stream()
        .map(line -> new PartRequest(line.sku(), line.quantity()))
        .toList();
    WithdrawalResult result = stock.withdraw(
        WithdrawalReason.MAINTENANCE, order.getId().toString(), kit);
    if (result.refused()) {
      String names = order.getParts().stream()
          .filter(line -> result.missing().stream().anyMatch(m -> m.sku().equals(line.sku())))
          .map(PartLine::name)
          .collect(Collectors.joining(", "));
      throw new MissingPartsException("Falta peça: " + names, result.missing());
    }
  }

  private ServiceOrder find(Long id) {
    return orders.findWithLockById(id)
        .orElseThrow(() -> new NotFoundException("Revisão não encontrada"));
  }
}
