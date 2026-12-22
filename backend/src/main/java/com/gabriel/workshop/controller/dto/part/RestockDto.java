package com.gabriel.workshop.controller.dto.part;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Reposição de uma gaveta.
 *
 * @param quantity quantas unidades entram
 */
public record RestockDto(
    @Min(value = 1, message = "Informe de 1 a 999 unidades")
    @Max(value = 999, message = "Informe de 1 a 999 unidades")
    int quantity
) {

}
