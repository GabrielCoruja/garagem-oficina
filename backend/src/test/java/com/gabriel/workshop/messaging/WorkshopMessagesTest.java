package com.gabriel.workshop.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gabriel.workshop.entity.ServiceOrder;
import com.gabriel.workshop.entity.WithdrawalStatus;
import com.gabriel.workshop.service.ServiceOrderService;
import com.gabriel.workshop.support.WorkshopTest;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;

@DisplayName("Mensagens da Loja e da Locadora")
class WorkshopMessagesTest extends WorkshopTest {

  @Autowired
  private ServiceOrderService service;

  private static Map<String, Object> order(String id, String sku, int quantity) {
    return Map.of("orderId", id, "items", List.of(Map.of("sku", sku, "quantity", quantity)));
  }

  private static Map<String, Object> rental(String plate, String name, int distance, int km) {
    return Map.of("rentalId", 9, "licensePlateId", plate, "carName", name,
        "distanceKm", distance, "odometerKm", km, "finishedAt", "2026-12-22T15:00:00Z");
  }

  @Test
  @DisplayName("Pedido com estoque: separa as peças e responde na mesma conversa")
  void reservesStock() {
    deliver("order.created", order("p1", "BRK-PAD", 2));

    assertThat(stockOf("BRK-PAD")).isEqualTo(4);
    assertThat(publishedTypes()).containsExactly("stock.changed", "stock.reserved");
    assertThat(published()).allSatisfy(message ->
        assertThat(message.path("correlationid").asString()).isEqualTo("conversa-1"));
  }

  @Test
  @DisplayName("Último motor pedido duas vezes: um leva, o outro recebe a recusa com o que falta")
  void refusesWhenThereIsNoStock() {
    deliver("order.created", order("p1", "MOT-120", 1));
    deliver("order.created", order("p2", "MOT-120", 1));

    assertThat(stockOf("MOT-120")).isZero();
    JsonNode refusal = published().getLast();
    assertThat(refusal.path("type").asString()).isEqualTo("stock.rejected");
    assertThat(refusal.path("data").toString()).isEqualTo("{\"orderId\":\"p2\",\"missing\":"
        + "[{\"sku\":\"MOT-120\",\"requested\":1,\"available\":0}]}");
  }

  @Test
  @DisplayName("Peça que não existe também é recusa, sem erro")
  void refusesUnknownParts() {
    deliver("order.created", order("p1", "NAO-TEM", 1));

    assertThat(publishedTypes()).containsExactly("stock.rejected");
  }

  @Test
  @DisplayName("Mensagem repetida, ou o mesmo pedido em outra mensagem, não tira peças de novo")
  void ignoresRepetition() {
    deliver("m1", "order.created", order("p1", "BRK-PAD", 2));
    deliver("m1", "order.created", order("p1", "BRK-PAD", 2));
    deliver("m2", "order.created", order("p1", "BRK-PAD", 2));

    assertThat(stockOf("BRK-PAD")).isEqualTo(4);
    assertThat(withdrawals.count()).isEqualTo(1);
  }

  @Test
  @DisplayName("Pedido cancelado: as peças voltam uma vez só")
  void returnsStock() {
    deliver("order.created", order("p1", "BRK-PAD", 2));
    deliver("order.cancelled", Map.of("orderId", "p1", "reason", "customer"));
    deliver("order.cancelled", Map.of("orderId", "p1", "reason", "timeout"));

    assertThat(stockOf("BRK-PAD")).isEqualTo(6);
    assertThat(withdrawals.findAll().getFirst().getStatus()).isEqualTo(WithdrawalStatus.RETURNED);
  }

  @Test
  @DisplayName("Cancelar um pedido que a Oficina nunca viu não faz nada")
  void ignoresUnknownCancellation() {
    deliver("order.cancelled", Map.of("orderId", "fantasma", "reason", "customer"));

    assertThat(published()).isEmpty();
  }

  @Test
  @DisplayName("Carro que não chegou aos 10.000 km segue na frota")
  void keepsDriving() {
    deliver("rental.finished", rental("YZA-3456", "Maverick", 300, 39_860));

    assertThat(serviceOrders.count()).isZero();
    assertThat(fleet.findById("YZA-3456").orElseThrow().getOdometerKm()).isEqualTo(39_860);
  }

  @Test
  @DisplayName("Carro que passou dos 10.000 km abre uma revisão, e só uma")
  void opensMaintenanceOnce() {
    deliver("rental.finished", rental("YZA-3456", "Maverick", 500, 40_060));
    deliver("rental.finished", rental("YZA-3456", "Maverick", 20, 40_080));

    assertThat(serviceOrders.count()).isEqualTo(1);
    assertThat(publishedTypes()).containsExactly("maintenance.opened");
  }

  @Test
  @DisplayName("Carro novo na frota conta a partir da última marca de 10.000 km")
  void learnsNewCars() {
    deliver("rental.finished", rental("GOL-1984", "Gol", 200, 10_100));

    assertThat(publishedTypes()).containsExactly("maintenance.opened");
  }

  @Test
  @DisplayName("Terminar a revisão gasta o kit, libera o carro e avisa a Loja")
  void finishesMaintenance() {
    deliver("rental.finished", rental("YZA-3456", "Maverick", 500, 40_060));
    ServiceOrder order = serviceOrders.findAll().getFirst();
    service.start(order.getId(), "ana");
    service.finish(order.getId());

    assertThat(stockOf("CAB-FLT")).isZero();
    assertThat(publishedTypes())
        .containsExactly("maintenance.opened", "stock.changed", "maintenance.finished");
    assertThat(published().getLast().path("data").path("nextAtKm").asInt()).isEqualTo(50_060);
  }

  @Test
  @DisplayName("Mensagem que ninguém entende dá erro e não deixa rastro no banco")
  void brokenMessagesLeaveNothingBehind() {
    assertThatThrownBy(() -> deliver("order.created", Map.of("orderId", "p1")))
        .hasMessage("Pedido sem itens");
    assertThatThrownBy(() -> deliver("pedido.estranho", Map.of()))
        .hasMessageContaining("desconhecida");
    assertThatThrownBy(() -> inbox.receive("{ json quebrado".getBytes()))
        .isInstanceOf(RuntimeException.class);

    assertThat(inboxRepository.count()).isZero();
    assertThat(published()).isEmpty();
  }

  @Test
  @DisplayName("Tudo o que a Oficina publica respeita o contrato da garagem")
  void followsTheContract() throws Exception {
    deliver("order.created", order("p1", "MOT-120", 1));
    deliver("order.created", order("p2", "MOT-120", 1));
    deliver("rental.finished", rental("YZA-3456", "Maverick", 500, 40_060));
    ServiceOrder order = serviceOrders.findAll().getFirst();
    service.start(order.getId(), "ana");
    service.finish(order.getId());

    Schema contract;
    try (InputStream file = getClass().getResourceAsStream("/garage-events.schema.json")) {
      contract = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
          .getSchema(file);
    }
    assertThat(publishedTypes()).contains("stock.reserved", "stock.rejected", "stock.changed",
        "maintenance.opened", "maintenance.finished");
    assertThat(published()).allSatisfy(message ->
        assertThat(contract.validate(message.toString(), InputFormat.JSON)).isEmpty());
  }
}
