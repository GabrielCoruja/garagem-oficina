package com.gabriel.workshop.service;

import com.gabriel.workshop.entity.User;
import com.gabriel.workshop.repository.UserRepository;
import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Pessoas que usam a Oficina.
 */
@Service
public class UserService implements UserDetailsService {

  private final UserRepository users;
  private final PasswordEncoder passwordEncoder;

  /**
   * Monta o serviço.
   *
   * @param users           pessoas
   * @param passwordEncoder quem embaralha as senhas
   */
  public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
    this.users = users;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Cadastra uma pessoa.
   *
   * @param user dados, com a senha ainda aberta
   * @return a pessoa gravada
   */
  public User create(User user) {
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    return users.save(user);
  }

  /**
   * Lista as pessoas.
   *
   * @return todas
   */
  public List<User> getAll() {
    return users.findAll();
  }

  @Override
  public UserDetails loadUserByUsername(String username) {
    return users.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("Pessoa não encontrada"));
  }
}
