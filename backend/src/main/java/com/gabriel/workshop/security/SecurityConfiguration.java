package com.gabriel.workshop.security;

import com.gabriel.workshop.controller.dto.ErrorMessageDto;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.json.JsonMapper;

/**
 * Quem entra em cada rota. O perfil exigido fica no método do controller.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

  private final SecurityFilter securityFilter;
  private final JsonMapper json;

  /**
   * Monta a configuração.
   *
   * @param securityFilter leitor do crachá
   * @param json           conversor para JSON
   */
  public SecurityConfiguration(SecurityFilter securityFilter, JsonMapper json) {
    this.securityFilter = securityFilter;
    this.json = json;
  }

  /**
   * Regras das rotas. Sem crachá a resposta é 401; com um crachá que não libera, 403.
   *
   * @param http configuração do Spring Security
   * @return a cadeia de filtros
   * @throws Exception se a configuração for inválida
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(AbstractHttpConfigurer::disable)
        .cors(Customizer.withDefaults())
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(authorize -> authorize
            .dispatcherTypeMatchers(DispatcherType.ASYNC, DispatcherType.ERROR).permitAll()
            .requestMatchers(HttpMethod.POST, "/users", "/auth/login").permitAll()
            .requestMatchers(HttpMethod.GET, "/stream", "/actuator/health/**").permitAll()
            .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
            .requestMatchers("/h2-console/**").permitAll()
            .anyRequest().authenticated())
        .exceptionHandling(errors -> errors
            .authenticationEntryPoint((request, response, error) ->
                answer(response, HttpStatus.UNAUTHORIZED, "Passe o crachá para continuar"))
            .accessDeniedHandler((request, response, error) ->
                answer(response, HttpStatus.FORBIDDEN, "Seu crachá não libera esta ação")))
        .headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin))
        .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  /**
   * Quem confere usuário e senha na entrada.
   *
   * @param configuration configuração do Spring Security
   * @return o gerenciador
   * @throws Exception se a configuração for inválida
   */
  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
      throws Exception {
    return configuration.getAuthenticationManager();
  }

  /**
   * Endereços que podem chamar a API pelo navegador. O crachá vai no cabeçalho, sem cookie.
   *
   * @param origins endereços separados por vírgula
   * @return as regras de CORS
   */
  @Bean
  public CorsConfigurationSource corsConfigurationSource(
      @Value("${garage.web-origins:*}") List<String> origins) {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(origins);
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
    configuration.setAllowedHeaders(List.of("*"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  private void answer(HttpServletResponse response, HttpStatus status, String message)
      throws IOException {
    response.setStatus(status.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    response.getWriter().write(json.writeValueAsString(new ErrorMessageDto(message)));
  }
}
