package com.gabriel.workshop.messaging;

import com.gabriel.workshop.messaging.WorkshopEvents.OrderCancelled;
import com.gabriel.workshop.messaging.WorkshopEvents.OrderCreated;
import com.gabriel.workshop.messaging.WorkshopEvents.RentalFinished;
import com.gabriel.workshop.service.ServiceOrderService;
import com.gabriel.workshop.service.StockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Trata cada mensagem uma vez só. O registro da mensagem, a mudança no estoque e a resposta
 * ficam na mesma transação.
 */
@Service
public class Inbox {

  private final InboxRepository repository;
  private final JsonMapper json;
  private final StockService stock;
  private final ServiceOrderService serviceOrders;

  /**
   * Monta a caixa de entrada.
   *
   * @param repository    mensagens já tratadas
   * @param json          conversor de JSON
   * @param stock         movimento de estoque
   * @param serviceOrders revisões
   */
  public Inbox(InboxRepository repository, JsonMapper json, StockService stock,
      ServiceOrderService serviceOrders) {
    this.repository = repository;
    this.json = json;
    this.stock = stock;
    this.serviceOrders = serviceOrders;
  }

  /**
   * Lê e trata uma mensagem.
   *
   * @param body mensagem em JSON
   */
  @Transactional
  public void receive(byte[] body) {
    JsonNode envelope = json.readTree(body);
    String id = required(envelope, "id");
    String type = required(envelope, "type");
    if (repository.existsById(id)) {
      return;
    }
    repository.save(new InboxMessage(id, type));
    Conversation.during(envelope.path("correlationid").asString(id),
        () -> handle(type, envelope.path("data")));
  }

  private void handle(String type, JsonNode data) {
    switch (type) {
      case "order.created" -> {
        OrderCreated order = json.treeToValue(data, OrderCreated.class);
        stock.reserveForOrder(order.orderId(), order.items());
      }
      case "order.cancelled" ->
          stock.returnFromOrder(json.treeToValue(data, OrderCancelled.class).orderId());
      case "rental.finished" ->
          serviceOrders.rentalFinished(json.treeToValue(data, RentalFinished.class));
      default -> throw new IllegalArgumentException("Mensagem desconhecida: " + type);
    }
  }

  private static String required(JsonNode envelope, String field) {
    String value = envelope.path(field).asString("");
    if (value.isBlank()) {
      throw new IllegalArgumentException("Mensagem sem " + field);
    }
    return value;
  }
}
