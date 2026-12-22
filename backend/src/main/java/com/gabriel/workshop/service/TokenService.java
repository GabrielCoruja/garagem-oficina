package com.gabriel.workshop.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Emite e confere os crachás (tokens JWT).
 */
@Service
public class TokenService {

  private static final String ISSUER = "garagem-oficina";

  private final Algorithm algorithm;

  /**
   * Monta o serviço.
   *
   * @param secret segredo que assina os crachás
   */
  public TokenService(@Value("${api.security.token.secret}") String secret) {
    this.algorithm = Algorithm.HMAC256(secret);
  }

  /**
   * Emite um crachá que vale por 24 horas.
   *
   * @param username dono do crachá
   * @return o token
   */
  public String generateToken(String username) {
    return JWT.create()
        .withIssuer(ISSUER)
        .withSubject(username)
        .withExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS))
        .sign(algorithm);
  }

  /**
   * Confere um crachá.
   *
   * @param token o token recebido
   * @return o dono, ou vazio se o crachá for falso ou estiver vencido
   */
  public Optional<String> validateToken(String token) {
    try {
      return Optional.of(JWT.require(algorithm).withIssuer(ISSUER).build()
          .verify(token).getSubject());
    } catch (JWTVerificationException error) {
      return Optional.empty();
    }
  }
}
