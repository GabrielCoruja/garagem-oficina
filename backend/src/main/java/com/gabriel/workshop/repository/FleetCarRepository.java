package com.gabriel.workshop.repository;

import com.gabriel.workshop.entity.FleetCar;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso aos carros da frota.
 */
public interface FleetCarRepository extends JpaRepository<FleetCar, String> {

}
