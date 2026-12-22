package com.gabriel.workshop.controller;

import com.gabriel.workshop.controller.dto.withdrawal.CounterSaleDto;
import com.gabriel.workshop.controller.dto.withdrawal.WithdrawalDto;
import com.gabriel.workshop.security.LeadersOnly;
import com.gabriel.workshop.service.PartRequest;
import com.gabriel.workshop.service.StockService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Saídas de estoque: pedidos da Loja, revisões e vendas no balcão.
 */
@RestController
@RequestMapping("/withdrawals")
public class WithdrawalController {

  private final StockService stock;

  /**
   * Monta o controller.
   *
   * @param stock movimento de estoque
   */
  public WithdrawalController(StockService stock) {
    this.stock = stock;
  }

  /**
   * Últimas retiradas.
   *
   * @return da mais nova à mais antiga
   */
  @GetMapping
  public List<WithdrawalDto> recent() {
    return stock.recentWithdrawals().stream().map(WithdrawalDto::fromEntity).toList();
  }

  /**
   * Registra uma venda no balcão.
   *
   * @param sale peças vendidas
   * @return a retirada
   */
  @PostMapping
  @LeadersOnly
  @ResponseStatus(HttpStatus.CREATED)
  public WithdrawalDto sell(@Valid @RequestBody CounterSaleDto sale) {
    List<PartRequest> items = sale.items().stream()
        .map(item -> new PartRequest(item.sku(), item.quantity()))
        .toList();
    return WithdrawalDto.fromEntity(stock.sellAtCounter(items));
  }
}
