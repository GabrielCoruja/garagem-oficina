package com.gabriel.workshop.controller.advice;

import com.gabriel.workshop.controller.dto.ErrorMessageDto;
import com.gabriel.workshop.exception.ConflictException;
import com.gabriel.workshop.exception.MissingPartsException;
import com.gabriel.workshop.exception.NotFoundException;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduz os erros em respostas que a tela entende. O que não está aqui segue para o Spring, que
 * responde 500 sem mostrar detalhes internos.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

  /**
   * O que foi pedido não existe.
   *
   * @param error o erro
   * @return a frase
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ErrorMessageDto notFound(NotFoundException error) {
    return new ErrorMessageDto(error.getMessage());
  }

  /**
   * O pedido não cabe na situação atual.
   *
   * @param error o erro
   * @return a frase e, se for o caso, as peças que faltam
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.CONFLICT)
  public ErrorMessageDto conflict(ConflictException error) {
    return error instanceof MissingPartsException parts
        ? new ErrorMessageDto(parts.getMessage(), null, parts.getMissing())
        : new ErrorMessageDto(error.getMessage());
  }

  /**
   * O banco recusou uma repetição.
   *
   * @param error o erro
   * @return a frase
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.CONFLICT)
  public ErrorMessageDto duplicated(DataIntegrityViolationException error) {
    String cause = String.valueOf(error.getMostSpecificCause().getMessage()).toLowerCase();
    return new ErrorMessageDto(cause.contains("users")
        ? "Nome de usuário ou e-mail já cadastrado" : "Já existe um registro com este código");
  }

  /**
   * Campos preenchidos de forma errada.
   *
   * @param error o erro
   * @return a frase e o problema de cada campo
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorMessageDto invalid(MethodArgumentNotValidException error) {
    Map<String, String> fields = error.getBindingResult().getFieldErrors().stream()
        .collect(Collectors.toMap(FieldError::getField,
            field -> String.valueOf(field.getDefaultMessage()), (first, second) -> first));
    return new ErrorMessageDto("Confira os campos", fields, null);
  }

  /**
   * O corpo do pedido não é um JSON que dê para ler.
   *
   * @param error o erro
   * @return a frase
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorMessageDto unreadable(HttpMessageNotReadableException error) {
    return new ErrorMessageDto("Não consegui ler os dados enviados");
  }

  /**
   * Usuário ou senha errados. A resposta é igual nos dois casos, para não contar quais usuários
   * existem.
   *
   * @param error o erro
   * @return a frase
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public ErrorMessageDto unauthorized(AuthenticationException error) {
    return new ErrorMessageDto("Usuário ou senha incorretos");
  }
}
