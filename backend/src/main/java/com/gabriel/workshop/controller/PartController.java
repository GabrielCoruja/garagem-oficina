package com.gabriel.workshop.controller;

import com.gabriel.workshop.controller.dto.part.PartDto;
import com.gabriel.workshop.controller.dto.part.PartInputDto;
import com.gabriel.workshop.controller.dto.part.RestockDto;
import com.gabriel.workshop.security.LeadersOnly;
import com.gabriel.workshop.service.PartService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Peças. Qualquer crachá consulta, só MANAGER e ADMIN mudam.
 */
@RestController
@RequestMapping("/parts")
public class PartController {

  private final PartService parts;

  /**
   * Monta o controller.
   *
   * @param parts serviço de peças
   */
  public PartController(PartService parts) {
    this.parts = parts;
  }

  /**
   * Lista as peças.
   *
   * @return todas, na ordem das gavetas
   */
  @GetMapping
  public List<PartDto> getAll() {
    return parts.getAll().stream().map(PartDto::fromEntity).toList();
  }

  /**
   * Cadastra uma peça.
   *
   * @param input dados
   * @return a peça gravada
   */
  @PostMapping
  @LeadersOnly
  @ResponseStatus(HttpStatus.CREATED)
  public PartDto create(@Valid @RequestBody PartInputDto input) {
    return PartDto.fromEntity(parts.create(input));
  }

  /**
   * Muda uma peça.
   *
   * @param id    número
   * @param input dados novos
   * @return a peça gravada
   */
  @PutMapping("/{id}")
  @LeadersOnly
  public PartDto update(@PathVariable Long id, @Valid @RequestBody PartInputDto input) {
    return PartDto.fromEntity(parts.update(id, input));
  }

  /**
   * Repõe uma gaveta.
   *
   * @param id    número
   * @param input quantidade
   * @return a peça com o estoque novo
   */
  @PostMapping("/{id}/restock")
  @LeadersOnly
  public PartDto restock(@PathVariable Long id, @Valid @RequestBody RestockDto input) {
    return PartDto.fromEntity(parts.restock(id, input.quantity()));
  }

  /**
   * Apaga uma peça.
   *
   * @param id número
   */
  @DeleteMapping("/{id}")
  @LeadersOnly
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void remove(@PathVariable Long id) {
    parts.remove(id);
  }
}
