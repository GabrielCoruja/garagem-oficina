package com.gabriel.workshop.controller.dto.part;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Reposição de uma gaveta.
 *
 * @param quantity quantas unidades entram
 */
public record RestockDto(
    @NotNull(message = "Informe de 1 a 999 unidades")
    @Min(value = 1, message = "Informe de 1 a 999 unidades")
    @Max(value = 999, message = "Informe de 1 a 999 unidades")
    Integer quantity
) {

}
