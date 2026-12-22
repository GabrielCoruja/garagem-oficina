package com.gabriel.workshop.repository;

import com.gabriel.workshop.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso às pessoas.
 */
public interface UserRepository extends JpaRepository<User, Long> {

  /**
   * Procura pelo nome de usuário.
   *
   * @param username nome de usuário
   * @return a pessoa, se existir
   */
  Optional<User> findByUsername(String username);
}
