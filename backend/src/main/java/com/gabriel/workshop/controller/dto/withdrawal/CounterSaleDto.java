package com.gabriel.workshop.controller.dto.withdrawal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Venda no balcão.
 *
 * @param items peças vendidas
 */
public record CounterSaleDto(
    @NotEmpty(message = "Informe pelo menos uma peça")
    List<@Valid Item> items
) {

  /**
   * Peça e quantidade.
   *
   * @param sku      código
   * @param quantity quantidade
   */
  public record Item(
      @NotBlank(message = "Informe o código da peça") String sku,
      @NotNull(message = "Informe a quantidade")
      @Min(value = 1, message = "Informe a quantidade") Integer quantity
  ) {

  }
}
