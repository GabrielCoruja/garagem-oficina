package com.gabriel.workshop.messaging;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@DisplayName("Tentativas e fila de erros")
class InboxListenerTest {

  private final Inbox inbox = mock(Inbox.class);
  private final RabbitTemplate rabbit = mock(RabbitTemplate.class);
  private final InboxListener listener = new InboxListener(inbox, rabbit);

  private static Message refused(long times) {
    MessageProperties properties = new MessageProperties();
    if (times > 0) {
      properties.setHeader("x-death", List.of(
          Map.of("queue", "workshop.retry", "reason", "expired", "count", times),
          Map.of("queue", "workshop.inbox", "reason", "rejected", "count", times)));
    }
    return new Message("{}".getBytes(), properties);
  }

  @Test
  @DisplayName("Nas duas primeiras falhas a mensagem é recusada para voltar depois")
  void retriesFirst() {
    doThrow(new IllegalStateException("banco ocupado")).when(inbox).receive(any());

    assertThatThrownBy(() -> listener.onMessage(refused(0)))
        .isInstanceOf(AmqpRejectAndDontRequeueException.class);
    assertThatThrownBy(() -> listener.onMessage(refused(1)))
        .isInstanceOf(AmqpRejectAndDontRequeueException.class);
    verify(rabbit, never()).send(anyString(), anyString(), any(Message.class));
  }

  @Test
  @DisplayName("Na terceira falha vai para a fila de erros, com o motivo")
  void givesUpAfterThreeAttempts() {
    doThrow(new IllegalArgumentException("Pedido sem itens")).when(inbox).receive(any());
    Message message = refused(2);

    assertThatCode(() -> listener.onMessage(message)).doesNotThrowAnyException();

    verify(rabbit).send("garage.dead", "workshop", message);
    Object reason = message.getMessageProperties().getHeaders().get("x-error");
    org.assertj.core.api.Assertions.assertThat(reason).isEqualTo("Pedido sem itens");
  }
}
