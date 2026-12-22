package com.gabriel.workshop.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gabriel.workshop.entity.ServiceOrder;
import com.gabriel.workshop.service.ServiceOrderService;
import com.gabriel.workshop.support.WorkshopTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class WorkshopApiTest extends WorkshopTest {

  private static final String DENIED = "Seu crachá não libera esta ação";

  private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request,
      String body) {
    return request.contentType(MediaType.APPLICATION_JSON).content(body);
  }

  private Long partId(String sku) {
    return parts.findAll().stream().filter(part -> part.getSku().equals(sku)).findFirst()
        .orElseThrow().getId();
  }

  @Nested
  @DisplayName("Entrada")
  class Login {

    @Test
    @DisplayName("Usuário e senha certos recebem o crachá com o perfil")
    void givesBadge() throws Exception {
      mvc.perform(send(post("/auth/login"), "{\"username\":\"ana\",\"password\":\"password\"}"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.token").isString())
          .andExpect(jsonPath("$.username").value("ana"))
          .andExpect(jsonPath("$.role").value("MANAGER"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"username\":\"ana\",\"password\":\"errada\"}",
        "{\"username\":\"ninguem\",\"password\":\"password\"}"})
    @DisplayName("Senha errada e usuário inexistente têm a mesma resposta")
    void refusesWrongCredentials(String body) throws Exception {
      mvc.perform(send(post("/auth/login"), body))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.message").value("Usuário ou senha incorretos"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bearer falso", "Basic YW5hOnBhc3N3b3Jk", "Bearer "})
    @DisplayName("Crachá falso responde 401, sem erro interno")
    void refusesFakeBadges(String header) throws Exception {
      mvc.perform(get("/parts").header("Authorization", header))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.message").value("Passe o crachá para continuar"));
    }
  }

  @Nested
  @DisplayName("Pessoas")
  class People {

    private static final String REGISTRATION = "{\"username\":\"%s\",\"password\":\"password\","
        + "\"email\":\"%s@email.com\",\"role\":\"ADMIN\"}";

    @Test
    @DisplayName("Cadastro público cria USER mesmo pedindo ADMIN, e não devolve a senha")
    void publicSignUpIgnoresRole() throws Exception {
      mvc.perform(send(post("/users"), REGISTRATION.formatted("novo", "novo")))
          .andExpect(status().isCreated())
          .andExpect(jsonPath("$.role").value("USER"))
          .andExpect(jsonPath("$.password").doesNotExist())
          .andExpect(jsonPath("$.email").doesNotExist());
    }

    @Test
    @DisplayName("Só ADMIN escolhe o perfil de quem cadastra")
    void onlyAdminChoosesRole() throws Exception {
      mvc.perform(send(post("/users"), REGISTRATION.formatted("um", "um"))
              .header("Authorization", badge("ana")))
          .andExpect(jsonPath("$.role").value("USER"));
      mvc.perform(send(post("/users"), REGISTRATION.formatted("dois", "dois"))
              .header("Authorization", badge("coruja")))
          .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @DisplayName("Nome repetido responde 409 com a frase certa")
    void refusesRepeatedName() throws Exception {
      mvc.perform(send(post("/users"), REGISTRATION.formatted("ana", "outra")))
          .andExpect(status().isConflict())
          .andExpect(jsonPath("$.message").value("Nome de usuário ou e-mail já cadastrado"));
    }

    @Test
    @DisplayName("Só ADMIN lista as pessoas")
    void onlyAdminListsPeople() throws Exception {
      mvc.perform(get("/users").header("Authorization", badge("coruja")))
          .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(3)));
      mvc.perform(get("/users").header("Authorization", badge("ana")))
          .andExpect(status().isForbidden());
    }
  }

  @Nested
  @DisplayName("Peças")
  class Parts {

    private static final String PNEU = "{\"sku\":\"%s\",\"name\":\"Pneu aro 15\",\"category\":"
        + "\"rodagem\",\"shelf\":\"D1\",\"priceCents\":52900,\"stock\":8,\"minimumStock\":4}";

    @Test
    @DisplayName("USER consulta, mas não repõe")
    void apprenticeOnlyLooks() throws Exception {
      mvc.perform(get("/parts").header("Authorization", badge("beto")))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$", hasSize(4)))
          .andExpect(jsonPath("$[0].shelf").value("A2"));
      mvc.perform(send(post("/parts/" + partId("BRK-PAD") + "/restock"), "{\"quantity\":5}")
              .header("Authorization", badge("beto")))
          .andExpect(status().isForbidden())
          .andExpect(jsonPath("$.message").value(DENIED));
      assertThat(stockOf("BRK-PAD")).isEqualTo(6);
    }

    @Test
    @DisplayName("MANAGER repõe, e a Loja fica sabendo")
    void leaderRestocks() throws Exception {
      mvc.perform(send(post("/parts/" + partId("BRK-PAD") + "/restock"), "{\"quantity\":5}")
              .header("Authorization", badge("ana")))
          .andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(11));
      assertThat(published().getFirst().path("data").toString())
          .isEqualTo("{\"items\":[{\"sku\":\"BRK-PAD\",\"available\":11}]}");
    }

    @Test
    @DisplayName("Cadastro: valida os campos e recusa código repetido")
    void validatesParts() throws Exception {
      mvc.perform(send(post("/parts"), PNEU.formatted("TIR-195"))
              .header("Authorization", badge("ana")))
          .andExpect(status().isCreated()).andExpect(jsonPath("$.stock").value(8));
      mvc.perform(send(post("/parts"), PNEU.formatted("TIR-195"))
              .header("Authorization", badge("ana")))
          .andExpect(status().isConflict())
          .andExpect(jsonPath("$.message").value("Já existe um registro com este código"));
      mvc.perform(send(post("/parts"), "{\"sku\":\"x\",\"priceCents\":-1}")
              .header("Authorization", badge("ana")))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors.sku").exists())
          .andExpect(jsonPath("$.errors.priceCents").exists());
    }

    @Test
    @DisplayName("Mudar o cadastro não mexe no estoque")
    void updateKeepsStock() throws Exception {
      mvc.perform(send(put("/parts/" + partId("BRK-PAD")), PNEU.formatted("BRK-PAD"))
              .header("Authorization", badge("ana")))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.name").value("Pneu aro 15"))
          .andExpect(jsonPath("$.stock").value(6));
      mvc.perform(send(put("/parts/999999"), PNEU.formatted("BRK-PAD"))
              .header("Authorization", badge("ana")))
          .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Venda no balcão: tudo ou nada")
    void sellsAtTheCounter() throws Exception {
      mvc.perform(send(post("/withdrawals"), "{\"items\":[{\"sku\":\"BRK-PAD\",\"quantity\":2},"
              + "{\"sku\":\"MOT-120\",\"quantity\":3}]}").header("Authorization", badge("ana")))
          .andExpect(status().isConflict())
          .andExpect(jsonPath("$.missing[0].sku").value("MOT-120"));
      assertThat(stockOf("BRK-PAD")).isEqualTo(6);
      mvc.perform(send(post("/withdrawals"), "{\"items\":[{\"sku\":\"BRK-PAD\",\"quantity\":2}]}")
              .header("Authorization", badge("ana")))
          .andExpect(status().isCreated())
          .andExpect(jsonPath("$.reason").value("COUNTER"))
          .andExpect(jsonPath("$.items[0].name").value("Pastilhas de freio"));
    }
  }

  @Nested
  @DisplayName("Revisões")
  class Maintenance {

    private Long open() {
      return serviceOrders.save(new ServiceOrder("YZA-3456", "Maverick", 40_060,
          ServiceOrderService.KIT)).getId();
    }

    @Test
    @DisplayName("Segue a ordem: começa, termina, e não repete")
    void followsTheSteps() throws Exception {
      String order = "/service-orders/" + open();
      mvc.perform(post(order + "/finish").header("Authorization", badge("ana")))
          .andExpect(status().isConflict())
          .andExpect(jsonPath("$.message").value("Comece a revisão antes de terminar"));
      mvc.perform(post(order + "/start").header("Authorization", badge("ana")))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
          .andExpect(jsonPath("$.mechanic").value("ana"))
          .andExpect(jsonPath("$.parts", hasSize(3)));
      mvc.perform(post(order + "/finish").header("Authorization", badge("ana")))
          .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DONE"));
      mvc.perform(post(order + "/finish").header("Authorization", badge("ana")))
          .andExpect(status().isConflict());
      mvc.perform(get("/fleet").header("Authorization", badge("beto")))
          .andExpect(jsonPath("$[0].nextAtKm").value(50_060));
    }

    @Test
    @DisplayName("Sem peça a revisão não termina, e diz qual falta")
    void needsParts() throws Exception {
      Long first = open();
      Long second = serviceOrders.save(new ServiceOrder("ABC-1234", "Corsa", 50_010,
          ServiceOrderService.KIT)).getId();
      for (Long id : new Long[] {first, second}) {
        mvc.perform(post("/service-orders/" + id + "/start")
            .header("Authorization", badge("ana"))).andExpect(status().isOk());
      }
      mvc.perform(post("/service-orders/" + first + "/finish")
          .header("Authorization", badge("ana"))).andExpect(status().isOk());
      mvc.perform(post("/service-orders/" + second + "/finish")
              .header("Authorization", badge("ana")))
          .andExpect(status().isConflict())
          .andExpect(jsonPath("$.message").value("Falta peça: Filtro de cabine"));
      assertThat(stockOf("BRK-PAD")).isEqualTo(5);
    }

    @Test
    @DisplayName("USER acompanha, mas não começa uma revisão")
    void apprenticeOnlyWatches() throws Exception {
      String order = "/service-orders/" + open();
      mvc.perform(get("/service-orders").header("Authorization", badge("beto")))
          .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
      mvc.perform(post(order + "/start").header("Authorization", badge("beto")))
          .andExpect(status().isForbidden());
    }
  }
}
