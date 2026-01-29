package br.com.jtest.precificacao;

/**
 * Dados imutaveis do cliente.
 */
public record Cliente(String id, TipoCliente tipo, boolean primeiraCompra) {
}
