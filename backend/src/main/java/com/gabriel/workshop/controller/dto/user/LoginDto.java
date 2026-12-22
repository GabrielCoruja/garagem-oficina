package com.gabriel.workshop.controller.dto.user;

import jakarta.validation.constraints.NotBlank;

/**
 * Dados de entrada.
 *
 * @param username nome de usuário
 * @param password senha
 */
public record LoginDto(
    @NotBlank(message = "Informe o usuário") String username,
    @NotBlank(message = "Informe a senha") String password
) {

}
