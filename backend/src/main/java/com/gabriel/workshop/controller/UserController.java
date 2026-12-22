package com.gabriel.workshop.controller;

import com.gabriel.workshop.controller.dto.TokenDto;
import com.gabriel.workshop.controller.dto.user.LoginDto;
import com.gabriel.workshop.controller.dto.user.UserCreateDto;
import com.gabriel.workshop.controller.dto.user.UserDto;
import com.gabriel.workshop.entity.User;
import com.gabriel.workshop.security.Role;
import com.gabriel.workshop.service.TokenService;
import com.gabriel.workshop.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Pessoas e entrada no sistema.
 */
@RestController
public class UserController {

  private final UserService users;
  private final AuthenticationManager authenticationManager;
  private final TokenService tokens;

  /**
   * Monta o controller.
   *
   * @param users                 serviço de pessoas
   * @param authenticationManager quem confere usuário e senha
   * @param tokens                quem emite os crachás
   */
  public UserController(UserService users, AuthenticationManager authenticationManager,
      TokenService tokens) {
    this.users = users;
    this.authenticationManager = authenticationManager;
    this.tokens = tokens;
  }

  /**
   * Cadastra uma pessoa. No cadastro público ela é sempre USER, que só consulta. Escolher outro
   * perfil é coisa de ADMIN.
   *
   * @param input          dados
   * @param authentication quem está cadastrando, se houver alguém com crachá
   * @return a pessoa gravada
   */
  @PostMapping("/users")
  @ResponseStatus(HttpStatus.CREATED)
  public UserDto createUser(@Valid @RequestBody UserCreateDto input,
      Authentication authentication) {
    User user = input.toEntity();
    user.setRole(isAdmin(authentication) && input.role() != null ? input.role() : Role.USER);
    return UserDto.fromEntity(users.create(user));
  }

  /**
   * Confere usuário e senha e entrega um crachá.
   *
   * @param login usuário e senha
   * @return o crachá
   */
  @PostMapping("/auth/login")
  public TokenDto login(@Valid @RequestBody LoginDto login) {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(login.username(), login.password()));
    User user = (User) authentication.getPrincipal();
    return new TokenDto(tokens.generateToken(user.getUsername()), user.getUsername(),
        user.getRole());
  }

  /**
   * Lista as pessoas.
   *
   * @return todas
   */
  @GetMapping("/users")
  @PreAuthorize("hasAuthority('ADMIN')")
  public List<UserDto> getAll() {
    return users.getAll().stream().map(UserDto::fromEntity).toList();
  }

  private static boolean isAdmin(Authentication authentication) {
    return authentication != null && authentication.getAuthorities().stream()
        .anyMatch(authority -> Role.ADMIN.name().equals(authority.getAuthority()));
  }
}
