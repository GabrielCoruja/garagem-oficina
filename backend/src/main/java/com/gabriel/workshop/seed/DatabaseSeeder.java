package com.gabriel.workshop.seed;

import com.gabriel.workshop.entity.FleetCar;
import com.gabriel.workshop.entity.Part;
import com.gabriel.workshop.entity.ServiceOrder;
import com.gabriel.workshop.entity.User;
import com.gabriel.workshop.repository.FleetCarRepository;
import com.gabriel.workshop.repository.PartRepository;
import com.gabriel.workshop.repository.ServiceOrderRepository;
import com.gabriel.workshop.security.Role;
import com.gabriel.workshop.service.ServiceOrderService;
import com.gabriel.workshop.service.UserService;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dados de exemplo. Só entram em um banco vazio: reiniciar a Oficina não apaga nada.
 */
@Profile("!test")
@Component
public class DatabaseSeeder implements CommandLineRunner {

  private static final String DEMO_PASSWORD = "password";

  private final PartRepository parts;
  private final FleetCarRepository fleet;
  private final ServiceOrderRepository orders;
  private final UserService users;

  /**
   * Monta o carregador.
   *
   * @param parts  peças
   * @param fleet  carros da frota
   * @param orders revisões
   * @param users  pessoas
   */
  public DatabaseSeeder(PartRepository parts, FleetCarRepository fleet,
      ServiceOrderRepository orders, UserService users) {
    this.parts = parts;
    this.fleet = fleet;
    this.orders = orders;
    this.users = users;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (parts.count() > 0) {
      return;
    }
    seedParts();
    seedFleet();
    seedOrders();
    users.create(new User(null, "coruja", "coruja@email.com", DEMO_PASSWORD, Role.ADMIN));
    users.create(new User(null, "ana", "ana@email.com", DEMO_PASSWORD, Role.MANAGER));
    users.create(new User(null, "beto", "beto@email.com", DEMO_PASSWORD, Role.USER));
  }

  private void seedParts() {
    parts.saveAll(List.of(
        new Part("BAT-MOD", "Módulo de bateria 5 kWh", "eletrica", "A1", 489_000, 4, 2),
        new Part("MOT-120", "Motor elétrico 120 cv", "eletrica", "A2", 1_290_000, 1, 1),
        new Part("CHG-CBL", "Cabo de recarga 5 m", "eletrica", "A3", 89_900, 9, 3),
        new Part("LGT-LED", "Farol redondo de LED", "acessorios", "A4", 64_900, 5, 2),
        new Part("BRK-PAD", "Pastilhas de freio", "freios", "B1", 21_990, 6, 4),
        new Part("BRK-DSC", "Disco de freio ventilado", "freios", "B2", 38_900, 5, 2),
        new Part("CLN-FLD", "Fluido de arrefecimento 1 L", "revisao", "B3", 5_990, 14, 6),
        new Part("CAB-FLT", "Filtro de cabine", "revisao", "B4", 4_590, 3, 4),
        new Part("WHL-15", "Roda de liga aro 15", "rodagem", "C1", 74_900, 8, 4),
        new Part("SUS-KIT", "Par de amortecedores", "rodagem", "C2", 189_900, 2, 2),
        new Part("STW-35", "Volante de três raios", "acessorios", "C3", 45_900, 3, 1),
        new Part("KEY-OWL", "Chaveiro da coruja", "acessorios", "C4", 2_990, 40, 10)));
  }

  private void seedFleet() {
    fleet.saveAll(List.of(
        new FleetCar("ABC-1234", "Corsa", 48_210, 40_000),
        new FleetCar("DEF-5678", "Opala", 71_640, 70_000),
        new FleetCar("GHI-9012", "Chevette", 96_480, 90_000),
        new FleetCar("JKL-3456", "Monza", 63_905, 60_000),
        new FleetCar("MNO-7890", "Fusca", 118_730, 110_000),
        new FleetCar("PQR-1234", "Brasilia", 84_020, 80_000),
        new FleetCar("STU-5678", "Kombi", 150_240, 140_000),
        new FleetCar("VWX-9012", "Corcel", 57_415, 50_000),
        new FleetCar("YZA-3456", "Maverick", 39_560, 30_000),
        new FleetCar("BCD-7890", "Fiesta", 22_180, 20_000)));
  }

  /** O Opala já passou pela revisão 1. A Kombi espera na revisão 2, como a Locadora mostra. */
  private void seedOrders() {
    ServiceOrder opala =
        new ServiceOrder("DEF-5678", "Opala", 70_000, ServiceOrderService.KIT);
    opala.start("ana");
    opala.finish();
    orders.save(opala);
    orders.save(new ServiceOrder("STU-5678", "Kombi", 150_240, ServiceOrderService.KIT));
  }
}
