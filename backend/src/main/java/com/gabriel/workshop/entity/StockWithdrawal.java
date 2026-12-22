package com.gabriel.workshop.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Registro de peças que saíram do estoque. O mesmo pedido não consegue tirar peças duas vezes:
 * o banco garante uma retirada só por motivo e referência.
 */
@Entity
@Table(name = "stock_withdrawals",
    uniqueConstraints = @UniqueConstraint(columnNames = {"reason", "reference"}))
public class StockWithdrawal {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private WithdrawalReason reason;

  @Column(length = 64)
  private String reference;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private WithdrawalStatus status = WithdrawalStatus.ACTIVE;

  @Column(nullable = false)
  private Instant createdAt = Instant.now();

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "stock_withdrawal_items",
      joinColumns = @JoinColumn(name = "withdrawal_id"))
  private List<PartLine> items = new ArrayList<>();

  /**
   * Usado pelo JPA.
   */
  protected StockWithdrawal() {
  }

  /**
   * Registra uma retirada.
   *
   * @param reason    motivo
   * @param reference número do pedido ou da revisão, ou nulo no balcão
   * @param items     peças retiradas
   */
  public StockWithdrawal(WithdrawalReason reason, String reference, List<PartLine> items) {
    this.reason = reason;
    this.reference = reference;
    this.items = new ArrayList<>(items);
  }

  /**
   * Marca que as peças voltaram.
   */
  public void giveBack() {
    status = WithdrawalStatus.RETURNED;
  }

  public Long getId() {
    return id;
  }

  public WithdrawalReason getReason() {
    return reason;
  }

  public String getReference() {
    return reference;
  }

  public WithdrawalStatus getStatus() {
    return status;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public List<PartLine> getItems() {
    return items;
  }
}
