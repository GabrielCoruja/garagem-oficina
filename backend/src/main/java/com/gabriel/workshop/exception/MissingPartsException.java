package com.gabriel.workshop.exception;

import com.gabriel.workshop.service.MissingPart;
import java.util.List;

/**
 * Não há peças suficientes na gaveta.
 */
public class MissingPartsException extends ConflictException {

  private final transient List<MissingPart> missing;

  /**
   * Cria o erro.
   *
   * @param message frase para quem usa a tela
   * @param missing o que falta
   */
  public MissingPartsException(String message, List<MissingPart> missing) {
    super(message);
    this.missing = missing;
  }

  public List<MissingPart> getMissing() {
    return missing;
  }
}
