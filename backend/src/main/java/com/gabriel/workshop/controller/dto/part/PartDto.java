package com.gabriel.workshop.controller.dto.part;

import com.gabriel.workshop.entity.Part;

/**
 * Peça como aparece na tela.
 *
 * @param id           número
 * @param sku          código
 * @param name         nome
 * @param category     grupo
 * @param shelf        gaveta
 * @param priceCents   preço em centavos
 * @param stock        quantidade guardada
 * @param minimumStock limite do aviso de estoque baixo
 */
public record PartDto(Long id, String sku, String name, String category, String shelf,
    int priceCents, int stock, int minimumStock) {

  /**
   * Converte a peça.
   *
   * @param part peça gravada
   * @return a resposta
   */
  public static PartDto fromEntity(Part part) {
    return new PartDto(part.getId(), part.getSku(), part.getName(), part.getCategory(),
        part.getShelf(), part.getPriceCents(), part.getStock(), part.getMinimumStock());
  }
}
