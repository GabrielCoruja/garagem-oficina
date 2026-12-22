package com.gabriel.workshop.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Como as senhas são guardadas. Fica separado da configuração de rotas para não criar um ciclo
 * com o serviço de pessoas.
 */
@Configuration
public class PasswordConfiguration {

  /**
   * Embaralhador de senhas.
   *
   * @return o BCrypt
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
