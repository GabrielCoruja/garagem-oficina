package com.gabriel.workshop.security;

import com.gabriel.workshop.service.TokenService;
import com.gabriel.workshop.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lê o crachá que vem no cabeçalho. Crachá falso, vencido ou de alguém que saiu não derruba o
 * pedido: ele segue como visitante, e a rota decide se aceita.
 */
@Component
public class SecurityFilter extends OncePerRequestFilter {

  private static final String PREFIX = "Bearer ";

  private final TokenService tokens;
  private final UserService users;

  /**
   * Monta o filtro.
   *
   * @param tokens quem confere os crachás
   * @param users  pessoas
   */
  public SecurityFilter(TokenService tokens, UserService users) {
    this.tokens = tokens;
    this.users = users;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {
    String header = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (header != null && header.startsWith(PREFIX)) {
      tokens.validateToken(header.substring(PREFIX.length())).ifPresent(this::enter);
    }
    filterChain.doFilter(request, response);
  }

  private void enter(String username) {
    try {
      UserDetails user = users.loadUserByUsername(username);
      SecurityContextHolder.getContext().setAuthentication(
          new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    } catch (UsernameNotFoundException gone) {
      SecurityContextHolder.clearContext();
    }
  }
}
