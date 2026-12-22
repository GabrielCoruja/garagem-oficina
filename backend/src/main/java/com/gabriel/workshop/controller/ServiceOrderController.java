package com.gabriel.workshop.controller;

import com.gabriel.workshop.controller.dto.order.FleetCarDto;
import com.gabriel.workshop.controller.dto.order.ServiceOrderDto;
import com.gabriel.workshop.security.LeadersOnly;
import com.gabriel.workshop.service.ServiceOrderService;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Revisões. Elas nascem de uma mensagem da Locadora, nunca da tela.
 */
@RestController
public class ServiceOrderController {

  private final ServiceOrderService serviceOrders;

  /**
   * Monta o controller.
   *
   * @param serviceOrders serviço de revisões
   */
  public ServiceOrderController(ServiceOrderService serviceOrders) {
    this.serviceOrders = serviceOrders;
  }

  /**
   * Últimas revisões.
   *
   * @return da mais nova à mais antiga
   */
  @GetMapping("/service-orders")
  public List<ServiceOrderDto> recent() {
    return serviceOrders.recent().stream().map(ServiceOrderDto::fromEntity).toList();
  }

  /**
   * Coloca o carro no elevador.
   *
   * @param id   número da revisão
   * @param user quem está com o crachá
   * @return a revisão
   */
  @PostMapping("/service-orders/{id}/start")
  @LeadersOnly
  public ServiceOrderDto start(@PathVariable Long id, Principal user) {
    return ServiceOrderDto.fromEntity(serviceOrders.start(id, user.getName()));
  }

  /**
   * Termina a revisão e devolve o carro.
   *
   * @param id número da revisão
   * @return a revisão
   */
  @PostMapping("/service-orders/{id}/finish")
  @LeadersOnly
  public ServiceOrderDto finish(@PathVariable Long id) {
    return ServiceOrderDto.fromEntity(serviceOrders.finish(id));
  }

  /**
   * Quanto falta para a revisão de cada carro.
   *
   * @return a frota
   */
  @GetMapping("/fleet")
  public List<FleetCarDto> fleet() {
    return serviceOrders.fleet().stream().map(FleetCarDto::fromEntity).toList();
  }
}
