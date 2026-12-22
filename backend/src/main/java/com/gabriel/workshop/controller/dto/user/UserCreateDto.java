package com.gabriel.workshop.controller.dto.user;

import com.gabriel.workshop.entity.User;
import com.gabriel.workshop.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados para cadastrar uma pessoa.
 *
 * @param username nome de usuário
 * @param password senha
 * @param email    e-mail
 * @param role     perfil pedido, que só vale quando quem cadastra é ADMIN
 */
public record UserCreateDto(
    @NotBlank(message = "Informe o usuário") String username,
    @NotBlank(message = "Informe a senha")
    @Size(min = 8, message = "Senha com 8 caracteres ou mais") String password,
    @NotBlank(message = "Informe o e-mail")
    @Email(message = "Confira o e-mail") String email,
    Role role
) {

  /**
   * Monta a pessoa.
   *
   * @return a pessoa, ainda sem gravar
   */
  public User toEntity() {
    return new User(null, username, email, password, role);
  }
}
