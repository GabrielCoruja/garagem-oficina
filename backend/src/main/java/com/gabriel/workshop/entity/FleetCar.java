package com.gabriel.workshop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * O que a Oficina sabe de cada carro da Locadora, aprendido pelas mensagens de fim de aluguel.
 */
@Entity
@Table(name = "fleet_cars")
public class FleetCar {

  /** Distância entre uma revisão e a próxima. */
  public static final int MAINTENANCE_INTERVAL_KM = 10_000;

  @Id
  @Column(length = 8)
  private String licensePlateId;

  @Column(nullable = false)
  private String carName;

  @Column(nullable = false)
  private int odometerKm;

  @Column(nullable = false)
  private int lastMaintenanceKm;

  /**
   * Usado pelo JPA.
   */
  protected FleetCar() {
  }

  /**
   * Registra um carro.
   *
   * @param licensePlateId    placa
   * @param carName           nome
   * @param odometerKm        quilometragem conhecida
   * @param lastMaintenanceKm quilometragem da última revisão
   */
  public FleetCar(String licensePlateId, String carName, int odometerKm, int lastMaintenanceKm) {
    this.licensePlateId = licensePlateId;
    this.carName = carName;
    this.odometerKm = odometerKm;
    this.lastMaintenanceKm = lastMaintenanceKm;
  }

  /**
   * Carro que a Oficina ainda não conhecia: conta a partir da última marca de 10.000 km.
   *
   * @param licensePlateId placa
   * @param carName        nome
   * @param kmBefore       quilometragem antes do aluguel que acabou de terminar
   * @return o carro registrado
   */
  public static FleetCar firstSeen(String licensePlateId, String carName, int kmBefore) {
    int lastMark = Math.floorDiv(kmBefore, MAINTENANCE_INTERVAL_KM) * MAINTENANCE_INTERVAL_KM;
    return new FleetCar(licensePlateId, carName, kmBefore, lastMark);
  }

  /**
   * Atualiza a quilometragem. Uma mensagem atrasada não faz o hodômetro voltar.
   *
   * @param km quilometragem informada pela Locadora
   */
  public void drivenTo(int km) {
    odometerKm = Math.max(odometerKm, km);
  }

  /**
   * Anota a revisão feita.
   *
   * @param km quilometragem do carro na revisão
   */
  public void maintainedAt(int km) {
    lastMaintenanceKm = km;
  }

  /**
   * Diz se o carro já rodou o bastante para parar.
   *
   * @return verdadeiro quando passou da próxima revisão
   */
  public boolean needsMaintenance() {
    return odometerKm >= getNextAtKm();
  }

  public int getNextAtKm() {
    return lastMaintenanceKm + MAINTENANCE_INTERVAL_KM;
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

  public int getLastMaintenanceKm() {
    return lastMaintenanceKm;
  }
}
