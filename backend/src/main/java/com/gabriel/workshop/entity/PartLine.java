package com.gabriel.workshop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Uma peça e a quantidade, dentro de uma retirada ou de uma revisão.
 *
 * @param sku      código da peça
 * @param name     nome da peça no momento do registro
 * @param quantity quantidade
 */
@Embeddable
public record PartLine(
    @Column(nullable = false, length = 12) String sku,
    @Column(nullable = false) String name,
    @Column(nullable = false) int quantity
) {

}
