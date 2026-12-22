package com.gabriel.workshop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Peça guardada em uma gaveta da Oficina. O SKU é o mesmo que a Loja usa para vender.
 */
@Entity
@Table(name = "parts")
public class Part {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 12)
  private String sku;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, length = 30)
  private String category;

  @Column(nullable = false, length = 4)
  private String shelf;

  @Column(nullable = false)
  private int priceCents;

  @Column(nullable = false)
  private int stock;

  @Column(nullable = false)
  private int minimumStock;

  /**
   * Usado pelo JPA.
   */
  protected Part() {
  }

  /**
   * Cria uma peça.
   *
   * @param sku          código da peça
   * @param name         nome que aparece na tela
   * @param category     grupo da peça
   * @param shelf        gaveta onde ela fica
   * @param priceCents   preço em centavos
   * @param stock        quantidade guardada
   * @param minimumStock quantidade que acende o aviso de estoque baixo
   */
  public Part(String sku, String name, String category, String shelf,
      int priceCents, int stock, int minimumStock) {
    this.sku = sku;
    this.stock = stock;
    describe(name, category, shelf);
    price(priceCents, minimumStock);
  }

  /**
   * Muda os dados de cadastro. O estoque só muda por entrada ou retirada.
   *
   * @param name     nome
   * @param category grupo
   * @param shelf    gaveta
   */
  public void describe(String name, String category, String shelf) {
    this.name = name;
    this.category = category;
    this.shelf = shelf;
  }

  /**
   * Muda o preço e o limite do aviso de estoque baixo.
   *
   * @param priceCents   preço em centavos
   * @param minimumStock limite do aviso
   */
  public void price(int priceCents, int minimumStock) {
    this.priceCents = priceCents;
    this.minimumStock = minimumStock;
  }

  /**
   * Coloca unidades na gaveta.
   *
   * @param quantity quantas entram
   */
  public void add(int quantity) {
    stock += quantity;
  }

  /**
   * Tira unidades da gaveta.
   *
   * @param quantity quantas saem
   */
  public void take(int quantity) {
    if (quantity > stock) {
      throw new IllegalStateException("Estoque insuficiente de " + sku);
    }
    stock -= quantity;
  }

  public Long getId() {
    return id;
  }

  public String getSku() {
    return sku;
  }

  public String getName() {
    return name;
  }

  public String getCategory() {
    return category;
  }

  public String getShelf() {
    return shelf;
  }

  public int getPriceCents() {
    return priceCents;
  }

  public int getStock() {
    return stock;
  }

  public int getMinimumStock() {
    return minimumStock;
  }
}
