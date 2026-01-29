package br.com.jtest.precificacao;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Cupom promocional por percentual com vigencia.
 */
public record Cupom(String codigo, BigDecimal percentual, LocalDate inicio, LocalDate fim) {
}
