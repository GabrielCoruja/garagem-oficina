package com.gabriel.workshop.support;

import com.gabriel.workshop.entity.FleetCar;
import com.gabriel.workshop.entity.Part;
import com.gabriel.workshop.entity.User;
import com.gabriel.workshop.messaging.Inbox;
import com.gabriel.workshop.messaging.InboxRepository;
import com.gabriel.workshop.messaging.OutboxRepository;
import com.gabriel.workshop.repository.FleetCarRepository;
import com.gabriel.workshop.repository.PartRepository;
import com.gabriel.workshop.repository.ServiceOrderRepository;
import com.gabriel.workshop.repository.StockWithdrawalRepository;
import com.gabriel.workshop.repository.UserRepository;
import com.gabriel.workshop.security.Role;
import com.gabriel.workshop.service.TokenService;
import com.gabriel.workshop.service.UserService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Base dos testes: aplicação inteira, banco H2 limpo e mensagens entregues sem RabbitMQ. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class WorkshopTest {

  @Autowired
  protected MockMvc mvc;
  @Autowired
  protected JsonMapper json;
  @Autowired
  protected Inbox inbox;
  @Autowired
  protected InboxRepository inboxRepository;
  @Autowired
  protected OutboxRepository outboxRepository;
  @Autowired
  protected PartRepository parts;
  @Autowired
  protected StockWithdrawalRepository withdrawals;
  @Autowired
  protected ServiceOrderRepository serviceOrders;
  @Autowired
  protected FleetCarRepository fleet;
  @Autowired
  protected UserRepository users;
  @Autowired
  protected UserService userService;
  @Autowired
  protected TokenService tokens;

  @BeforeEach
  void cleanDatabase() {
    outboxRepository.deleteAll();
    inboxRepository.deleteAllInBatch();
    withdrawals.deleteAll();
    serviceOrders.deleteAll();
    fleet.deleteAll();
    parts.deleteAll();
    users.deleteAll();
    parts.saveAll(List.of(
        new Part("MOT-120", "Motor elétrico 120 cv", "eletrica", "A2", 1_290_000, 1, 1),
        new Part("BRK-PAD", "Pastilhas de freio", "freios", "B1", 21_990, 6, 4),
        new Part("CLN-FLD", "Fluido de arrefecimento 1 L", "revisao", "B3", 5_990, 14, 6),
        new Part("CAB-FLT", "Filtro de cabine", "revisao", "B4", 4_590, 1, 4)));
    fleet.save(new FleetCar("YZA-3456", "Maverick", 39_560, 30_000));
    userService.create(new User(null, "coruja", "coruja@email.com", "password", Role.ADMIN));
    userService.create(new User(null, "ana", "ana@email.com", "password", Role.MANAGER));
    userService.create(new User(null, "beto", "beto@email.com", "password", Role.USER));
  }

  protected String badge(String username) {
    return "Bearer " + tokens.generateToken(username);
  }

  protected int stockOf(String sku) {
    return parts.findAll().stream().filter(part -> part.getSku().equals(sku)).findFirst()
        .orElseThrow().getStock();
  }

  protected void deliver(String type, Map<String, ?> data) {
    deliver(UUID.randomUUID().toString(), type, data);
  }

  protected void deliver(String id, String type, Map<String, ?> data) {
    inbox.receive(json.writeValueAsString(Map.of("specversion", "1.0", "id", id, "source",
        "/garagem/store", "type", type, "correlationid", "conversa-1", "data", data))
        .getBytes(StandardCharsets.UTF_8));
  }

  /** Mensagens que esperam na caixa de saída, na ordem em que foram escritas. */
  protected List<JsonNode> published() {
    return outboxRepository.findTop50BySentAtIsNullOrderBySeqAsc().stream()
        .map(message -> json.readTree(message.getPayload()))
        .toList();
  }

  protected List<String> publishedTypes() {
    return published().stream().map(message -> message.path("type").asString()).toList();
  }
}
