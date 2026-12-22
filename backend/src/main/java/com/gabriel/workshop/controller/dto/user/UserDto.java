package com.gabriel.workshop.controller.dto.user;

import com.gabriel.workshop.entity.User;
import com.gabriel.workshop.security.Role;

/**
 * Pessoa como aparece na tela.
 *
 * @param id       número
 * @param username nome de usuário
 * @param role     perfil
 */
public record UserDto(Long id, String username, Role role) {

  /**
   * Converte a pessoa.
   *
   * @param user pessoa gravada
   * @return a resposta
   */
  public static UserDto fromEntity(User user) {
    return new UserDto(
        user.getId(),
        user.getUsername(),
        user.getRole()
    );
  }

}
