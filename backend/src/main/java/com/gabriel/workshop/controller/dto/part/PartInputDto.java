package com.gabriel.workshop.controller.dto.part;

import com.gabriel.workshop.entity.Part;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Dados para cadastrar ou mudar uma peça.
 *
 * @param sku          código, só letras maiúsculas, números e hífen
 * @param name         nome
 * @param category     grupo
 * @param shelf        gaveta
 * @param priceCents   preço em centavos
 * @param stock        quantidade inicial, usada só no cadastro
 * @param minimumStock limite do aviso de estoque baixo
 */
public record PartInputDto(
    @Pattern(regexp = "^[A-Z0-9-]{3,12}$", message = "Código com 3 a 12 letras ou números")
    @NotBlank(message = "Informe o código")
    String sku,
    @NotBlank(message = "Informe o nome")
    @Size(max = 80, message = "Nome com até 80 letras")
    String name,
    @NotBlank(message = "Informe o grupo")
    String category,
    @Pattern(regexp = "^[A-Z][0-9]{1,2}$", message = "Gaveta no formato A1")
    @NotBlank(message = "Informe a gaveta")
    String shelf,
    @NotNull(message = "Informe o preço")
    @PositiveOrZero(message = "O preço não pode ser negativo")
    Integer priceCents,
    @NotNull(message = "Informe o estoque")
    @PositiveOrZero(message = "O estoque não pode ser negativo")
    Integer stock,
    @NotNull(message = "Informe o mínimo")
    @PositiveOrZero(message = "O mínimo não pode ser negativo")
    Integer minimumStock
) {

  /**
   * Monta a peça.
   *
   * @return a peça, ainda sem gravar
   */
  public Part toEntity() {
    return new Part(sku, name, category, shelf, priceCents, stock, minimumStock);
  }
}
