package br.com.jtest.precificacao;

import java.math.BigDecimal;

/**
 * Item imutavel do pedido.
 */
public record ItemPedido(String sku, int quantidade, BigDecimal precoUnitario) {
}
