package br.com.jtest.precificacao;

import java.math.BigDecimal;

/**
 * Resumo financeiro final do pedido.
 */
public record ResumoPedido(BigDecimal subtotal,
                           BigDecimal desconto,
                           BigDecimal frete,
                           BigDecimal imposto,
                           BigDecimal total,
                           int totalItens) {
}
