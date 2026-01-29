package br.com.jtest.precificacao;

import java.time.LocalDate;
import java.util.List;

/**
 * Pedido de compra com destino e regras opcionais.
 */
public record Pedido(List<ItemPedido> itens,
                     String ufDestino,
                     Cliente cliente,
                     LocalDate dataCompra,
                     Cupom cupom) {
}
