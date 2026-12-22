package com.gabriel.workshop.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Revisão de um carro da Locadora.
 */
@Entity
@Table(name = "service_orders")
public class ServiceOrder {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 8)
  private String licensePlateId;

  @Column(nullable = false)
  private String carName;

  @Column(nullable = false)
  private int odometerKm;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ServiceOrderStatus status = ServiceOrderStatus.OPEN;

  @Column(nullable = false)
  private Instant openedAt = Instant.now();

  private Instant startedAt;

  private Instant finishedAt;

  private String mechanic;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "service_order_parts",
      joinColumns = @JoinColumn(name = "service_order_id"))
  private List<PartLine> parts = new ArrayList<>();

  /**
   * Usado pelo JPA.
   */
  protected ServiceOrder() {
  }

  /**
   * Abre uma revisão.
   *
   * @param licensePlateId placa
   * @param carName        nome do carro
   * @param odometerKm     quilometragem na chegada
   * @param parts          peças que a revisão gasta
   */
  public ServiceOrder(String licensePlateId, String carName, int odometerKm,
      List<PartLine> parts) {
    this.licensePlateId = licensePlateId;
    this.carName = carName;
    this.odometerKm = odometerKm;
    this.parts = new ArrayList<>(parts);
  }

  /**
   * Coloca o carro no elevador.
   *
   * @param mechanic quem assumiu a revisão
   */
  public void start(String mechanic) {
    this.mechanic = mechanic;
    status = ServiceOrderStatus.IN_PROGRESS;
    startedAt = Instant.now();
  }

  /**
   * Libera o carro.
   */
  public void finish() {
    status = ServiceOrderStatus.DONE;
    finishedAt = Instant.now();
  }

  public Long getId() {
    return id;
  }

  public String getLicensePlateId() {
    return licensePlateId;
  }

  public String getCarName() {
    return carName;
  }

  public int getOdometerKm() {
    return odometerKm;
  }

  public ServiceOrderStatus getStatus() {
    return status;
  }

  public Instant getOpenedAt() {
    return openedAt;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public Instant getFinishedAt() {
    return finishedAt;
  }

  public String getMechanic() {
    return mechanic;
  }

  public List<PartLine> getParts() {
    return parts;
  }
}
