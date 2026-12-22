package com.gabriel.workshop.service;

import com.gabriel.workshop.controller.dto.part.PartInputDto;
import com.gabriel.workshop.entity.Part;
import com.gabriel.workshop.exception.NotFoundException;
import com.gabriel.workshop.repository.PartRepository;
import com.gabriel.workshop.stream.ChangeStream;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cadastro das peças e reposição das gavetas.
 */
@Service
public class PartService {

  private final PartRepository parts;
  private final StockService stock;
  private final ChangeStream screens;

  /**
   * Monta o serviço.
   *
   * @param parts   peças
   * @param stock   movimento de estoque
   * @param screens telas abertas
   */
  public PartService(PartRepository parts, StockService stock, ChangeStream screens) {
    this.parts = parts;
    this.stock = stock;
    this.screens = screens;
  }

  /**
   * Lista as peças na ordem das gavetas.
   *
   * @return todas as peças
   */
  @Transactional(readOnly = true)
  public List<Part> getAll() {
    return parts.findAllByOrderByShelf();
  }

  /**
   * Cadastra uma peça e conta à Loja quantas existem.
   *
   * @param input dados da peça
   * @return a peça gravada
   */
  @Transactional
  public Part create(PartInputDto input) {
    Part part = parts.saveAndFlush(input.toEntity());
    stock.announce(List.of(part));
    return part;
  }

  /**
   * Muda os dados de uma peça. O código e o estoque não mudam por aqui.
   *
   * @param id    número da peça
   * @param input dados novos
   * @return a peça gravada
   */
  @Transactional
  public Part update(Long id, PartInputDto input) {
    Part part = find(id);
    part.describe(input.name(), input.category(), input.shelf());
    part.price(input.priceCents(), input.minimumStock());
    screens.changed();
    return part;
  }

  /**
   * Repõe uma gaveta.
   *
   * @param id       número da peça
   * @param quantity quantas unidades entram
   * @return a peça com o estoque novo
   */
  @Transactional
  public Part restock(Long id, int quantity) {
    Part part = find(id);
    part.add(quantity);
    stock.announce(List.of(part));
    return part;
  }

  /**
   * Apaga uma peça.
   *
   * @param id número da peça
   */
  @Transactional
  public void remove(Long id) {
    parts.delete(find(id));
    screens.changed();
  }

  private Part find(Long id) {
    return parts.findWithLockById(id)
        .orElseThrow(() -> new NotFoundException("Peça não encontrada"));
  }
}
