package com.gabriel.workshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Oficina da Garagem Coruja: peças, revisões e estoque.
 */
@EnableScheduling
@SpringBootApplication
public class WorkshopApplication {

  /**
   * Ponto de partida da aplicação.
   *
   * @param args argumentos da linha de comando
   */
  public static void main(String[] args) {
    SpringApplication.run(WorkshopApplication.class, args);
  }
}
