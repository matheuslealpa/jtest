package br.com.jtest.precificacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Motor deterministico com regras de precificacao.
 */
public final class MotorPrecificacao {
  private static final BigDecimal ZERO = new BigDecimal("0.00");
  private static final BigDecimal DESCONTO_MAXIMO = new BigDecimal("0.15");
  private static final BigDecimal DESCONTO_VOLUME_5 = new BigDecimal("0.05");
  private static final BigDecimal DESCONTO_VOLUME_10 = new BigDecimal("0.08");
  private static final BigDecimal DESCONTO_PREMIUM = new BigDecimal("0.03");
  private static final BigDecimal DESCONTO_PRIMEIRA_COMPRA = new BigDecimal("0.02");

  private static final Set<String> UFS = Set.of(
      "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS",
      "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC",
      "SP", "SE", "TO"
  );

  private MotorPrecificacao() {
  }

  public static ResumoPedido calcular(Pedido pedido) {
    List<String> erros = validarPedido(pedido);
    if (!erros.isEmpty()) {
      throw new IllegalArgumentException(String.join("; ", erros));
    }

    BigDecimal subtotal = calcularSubtotal(pedido.itens());
    int totalItens = calcularTotalItens(pedido.itens());
    BigDecimal desconto = calcularDesconto(subtotal, totalItens, pedido.cliente(), pedido.cupom());
    BigDecimal frete = calcularFrete(pedido.ufDestino(), subtotal);
    BigDecimal imposto = calcularImposto(pedido.ufDestino(), subtotal.subtract(desconto));
    BigDecimal total = arredondar(subtotal.subtract(desconto).add(frete).add(imposto));

    return new ResumoPedido(subtotal, desconto, frete, imposto, total, totalItens);
  }

  static BigDecimal calcularSubtotal(List<ItemPedido> itens) {
    BigDecimal subtotal = ZERO;
    for (ItemPedido item : itens) {
      subtotal = subtotal.add(item.precoUnitario().multiply(new BigDecimal(item.quantidade())));
    }
    return arredondar(subtotal);
  }

  static int calcularTotalItens(List<ItemPedido> itens) {
    int total = 0;
    for (ItemPedido item : itens) {
      total += item.quantidade();
    }
    return total;
  }

  static BigDecimal calcularDesconto(BigDecimal subtotal, int totalItens, Cliente cliente, Cupom cupom) {
    BigDecimal percentual = ZERO;

    if (totalItens >= 10) {
      percentual = percentual.add(DESCONTO_VOLUME_10);
    } else if (totalItens >= 5) {
      percentual = percentual.add(DESCONTO_VOLUME_5);
    }

    if (cliente.tipo() == TipoCliente.PREMIUM) {
      percentual = percentual.add(DESCONTO_PREMIUM);
    }

    if (cliente.primeiraCompra()) {
      percentual = percentual.add(DESCONTO_PRIMEIRA_COMPRA);
    }

    if (cupom != null) {
      percentual = percentual.add(cupom.percentual());
    }

    if (percentual.compareTo(DESCONTO_MAXIMO) > 0) {
      percentual = DESCONTO_MAXIMO;
    }

    return arredondar(subtotal.multiply(percentual));
  }

  static BigDecimal calcularFrete(String uf, BigDecimal subtotal) {
    if (subtotal.compareTo(new BigDecimal("300.00")) >= 0) {
      return ZERO;
    }

    return switch (uf) {
      case "SP" -> new BigDecimal("12.00");
      case "RJ" -> new BigDecimal("15.00");
      case "MG" -> new BigDecimal("13.00");
      case "ES" -> new BigDecimal("14.00");
      case "PR", "SC", "RS" -> new BigDecimal("18.00");
      case "GO", "DF", "MT", "MS" -> new BigDecimal("20.00");
      case "BA", "SE", "AL", "PE", "PB", "RN", "CE", "PI", "MA" -> new BigDecimal("22.00");
      case "AM", "RR", "AP", "PA", "TO", "RO", "AC" -> new BigDecimal("25.00");
      default -> new BigDecimal("22.00");
    };
  }

  static BigDecimal calcularImposto(String uf, BigDecimal base) {
    BigDecimal percentual = switch (uf) {
      case "SP" -> new BigDecimal("0.12");
      case "RJ" -> new BigDecimal("0.14");
      case "MG" -> new BigDecimal("0.13");
      default -> new BigDecimal("0.10");
    };
    return arredondar(base.multiply(percentual));
  }

  static List<String> validarPedido(Pedido pedido) {
    if (pedido == null) {
      return List.of("pedido nao pode ser nulo");
    }

    List<String> erros = new java.util.ArrayList<>();

    if (pedido.itens() == null || pedido.itens().isEmpty()) {
      erros.add("itens nao pode ser vazio");
    } else {
      for (int i = 0; i < pedido.itens().size(); i++) {
        ItemPedido item = pedido.itens().get(i);
        if (item == null) {
          erros.add("item " + i + " nao pode ser nulo");
          continue;
        }
        if (isBlank(item.sku())) {
          erros.add("item " + i + " sku invalido");
        }
        if (item.quantidade() <= 0) {
          erros.add("item " + i + " quantidade invalida");
        }
        if (item.precoUnitario() == null || item.precoUnitario().compareTo(ZERO) <= 0) {
          erros.add("item " + i + " precoUnitario invalido");
        }
      }
    }

    if (isBlank(pedido.ufDestino()) || !UFS.contains(pedido.ufDestino())) {
      erros.add("ufDestino invalido");
    }

    if (pedido.cliente() == null) {
      erros.add("cliente nao pode ser nulo");
    } else {
      if (isBlank(pedido.cliente().id())) {
        erros.add("cliente id invalido");
      }
      if (pedido.cliente().tipo() == null) {
        erros.add("cliente tipo invalido");
      }
    }

    if (pedido.dataCompra() == null) {
      erros.add("dataCompra nao pode ser nula");
    }

    if (pedido.cupom() != null) {
      validarCupom(pedido.cupom(), pedido.dataCompra(), erros);
    }

    return erros;
  }

  private static void validarCupom(Cupom cupom, LocalDate dataCompra, List<String> erros) {
    if (cupom == null) {
      return;
    }
    if (isBlank(cupom.codigo())) {
      erros.add("cupom codigo invalido");
    }
    if (cupom.percentual() == null || cupom.percentual().compareTo(ZERO) <= 0
        || cupom.percentual().compareTo(new BigDecimal("0.30")) > 0) {
      erros.add("cupom percentual invalido");
    }
    if (cupom.inicio() == null || cupom.fim() == null || cupom.inicio().isAfter(cupom.fim())) {
      erros.add("cupom periodo invalido");
    } else if (dataCompra != null) {
      if (dataCompra.isBefore(cupom.inicio()) || dataCompra.isAfter(cupom.fim())) {
        erros.add("cupom fora da vigencia");
      }
    }
  }

  private static BigDecimal arredondar(BigDecimal valor) {
    return valor.setScale(2, RoundingMode.HALF_UP);
  }

  private static boolean isBlank(String valor) {
    return valor == null || valor.trim().isEmpty();
  }
}
