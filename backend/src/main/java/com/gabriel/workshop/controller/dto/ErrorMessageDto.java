package com.gabriel.workshop.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.gabriel.workshop.service.MissingPart;
import java.util.List;
import java.util.Map;

/**
 * Resposta de erro.
 *
 * @param message frase para quem usa a tela
 * @param errors  erro de cada campo, quando o problema é no preenchimento
 * @param missing peças que faltaram, quando o problema é estoque
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorMessageDto(String message, Map<String, String> errors,
    List<MissingPart> missing) {

  /**
   * Erro que se explica só com a frase.
   *
   * @param message a frase
   */
  public ErrorMessageDto(String message) {
    this(message, null, null);
  }
}
