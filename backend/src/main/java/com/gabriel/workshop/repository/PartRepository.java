package com.gabriel.workshop.repository;

import com.gabriel.workshop.entity.Part;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/**
 * Acesso às peças.
 */
public interface PartRepository extends JpaRepository<Part, Long> {

  /**
   * Lê as peças e segura as linhas até o fim da transação. A ordem fixa evita que duas
   * retiradas travem uma à outra.
   *
   * @param skus códigos procurados
   * @return peças encontradas, em ordem de código
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  List<Part> findBySkuInOrderBySku(Collection<String> skus);

  /**
   * Lê uma peça e segura a linha até o fim da transação.
   *
   * @param id número da peça
   * @return a peça, se existir
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<Part> findWithLockById(Long id);

  /**
   * Lista as peças na ordem das gavetas.
   *
   * @return todas as peças
   */
  List<Part> findAllByOrderByShelf();
}
