package com.gabriel.workshop.repository;

import com.gabriel.workshop.entity.ServiceOrder;
import com.gabriel.workshop.entity.ServiceOrderStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/**
 * Acesso às revisões.
 */
public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {

  /**
   * Diz se o carro já tem uma revisão que não terminou.
   *
   * @param licensePlateId placa
   * @param status         etapa que não conta
   * @return verdadeiro se houver revisão em outra etapa
   */
  boolean existsByLicensePlateIdAndStatusNot(String licensePlateId, ServiceOrderStatus status);

  /**
   * Lê uma revisão e segura a linha até o fim da transação.
   *
   * @param id número da revisão
   * @return a revisão, se existir
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<ServiceOrder> findWithLockById(Long id);

  /**
   * Últimas revisões.
   *
   * @return até 40 registros, do mais novo ao mais antigo
   */
  List<ServiceOrder> findTop40ByOrderByIdDesc();
}
