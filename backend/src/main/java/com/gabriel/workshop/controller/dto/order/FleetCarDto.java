package com.gabriel.workshop.controller.dto.order;

import com.gabriel.workshop.entity.FleetCar;

/**
 * Carro da frota como aparece na tela.
 *
 * @param licensePlateId    placa
 * @param carName           nome
 * @param odometerKm        quilometragem conhecida
 * @param lastMaintenanceKm última revisão
 * @param nextAtKm          próxima revisão
 */
public record FleetCarDto(String licensePlateId, String carName, int odometerKm,
    int lastMaintenanceKm, int nextAtKm) {

  /**
   * Converte o carro.
   *
   * @param car carro gravado
   * @return a resposta
   */
  public static FleetCarDto fromEntity(FleetCar car) {
    return new FleetCarDto(car.getLicensePlateId(), car.getCarName(), car.getOdometerKm(),
        car.getLastMaintenanceKm(), car.getNextAtKm());
  }
}
