package br.com.jtest.precificacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MotorPrecificacaoTest {
  @Test
  void calculaSubtotal_comMultiplosItens() {
    List<ItemPedido> itens = List.of(
        new ItemPedido("SKU-1", 2, new BigDecimal("19.90")),
        new ItemPedido("SKU-2", 1, new BigDecimal("5.10"))
    );

    BigDecimal subtotal = MotorPrecificacao.calcularSubtotal(itens);

    assertThat(subtotal).isEqualByComparingTo("44.90");
  }

  @Test
  void aplicaLimiteDeDescontoMaximo() {
    Cliente cliente = new Cliente("c1", TipoCliente.PREMIUM, true);
    Cupom cupom = new Cupom("PROMO", new BigDecimal("0.20"),
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));

    BigDecimal desconto = MotorPrecificacao.calcularDesconto(
        new BigDecimal("100.00"), 10, cliente, cupom);

    assertThat(desconto).isEqualByComparingTo("15.00");
  }

  @Test
  void freteGratis_aPartirDe300() {
    BigDecimal frete = MotorPrecificacao.calcularFrete("SP", new BigDecimal("300.00"));

    assertThat(frete).isEqualByComparingTo("0.00");
  }

  @Test
  void impostoUsaBaseComDesconto() {
    BigDecimal imposto = MotorPrecificacao.calcularImposto("RJ", new BigDecimal("200.00"));

    assertThat(imposto).isEqualByComparingTo("28.00");
  }

  @Test
  void calculaResumoCompleto_comRegrasCombinadas() {
    Pedido pedido = pedidoPadrao();

    ResumoPedido resumo = MotorPrecificacao.calcular(pedido);

    assertThat(resumo.subtotal()).isEqualByComparingTo("250.00");
    assertThat(resumo.desconto()).isEqualByComparingTo("37.50");
    assertThat(resumo.frete()).isEqualByComparingTo("12.00");
    assertThat(resumo.imposto()).isEqualByComparingTo("25.50");
    assertThat(resumo.total()).isEqualByComparingTo("250.00");
    assertThat(resumo.totalItens()).isEqualTo(3);
  }

  @ParameterizedTest
  @CsvSource({
      "SP,12.00",
      "RJ,15.00",
      "MG,13.00",
      "RS,18.00",
      "DF,20.00",
      "BA,22.00",
      "AM,25.00"
  })
  void frete_porRegiao(String uf, String esperado) {
    BigDecimal frete = MotorPrecificacao.calcularFrete(uf, new BigDecimal("100.00"));

    assertThat(frete).isEqualByComparingTo(esperado);
  }

  @Test
  void validaPedido_comErros() {
    Pedido pedido = new Pedido(
        List.of(new ItemPedido(" ", 0, new BigDecimal("0"))),
        "XX",
        new Cliente(" ", null, false),
        null,
        new Cupom(" ", new BigDecimal("0.50"),
            LocalDate.of(2025, 12, 31), LocalDate.of(2025, 1, 1))
    );

    assertThatThrownBy(() -> MotorPrecificacao.calcular(pedido))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("sku invalido")
        .hasMessageContaining("quantidade invalida")
        .hasMessageContaining("precoUnitario invalido")
        .hasMessageContaining("ufDestino invalido")
        .hasMessageContaining("cliente id invalido")
        .hasMessageContaining("cliente tipo invalido")
        .hasMessageContaining("dataCompra nao pode ser nula")
        .hasMessageContaining("cupom percentual invalido")
        .hasMessageContaining("cupom periodo invalido");
  }

  @Test
  void validaCupom_foraDaVigencia() {
    Pedido pedido = new Pedido(
        List.of(new ItemPedido("SKU-1", 1, new BigDecimal("10.00"))),
        "SP",
        new Cliente("c1", TipoCliente.REGULAR, false),
        LocalDate.of(2025, 6, 1),
        new Cupom("PROMO", new BigDecimal("0.10"),
            LocalDate.of(2025, 7, 1), LocalDate.of(2025, 7, 31))
    );

    assertThatThrownBy(() -> MotorPrecificacao.calcular(pedido))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("cupom fora da vigencia");
  }

  private Pedido pedidoPadrao() {
    List<ItemPedido> itens = List.of(
        new ItemPedido("SKU-1", 2, new BigDecimal("100.00")),
        new ItemPedido("SKU-2", 1, new BigDecimal("50.00"))
    );

    Cliente cliente = new Cliente("c1", TipoCliente.PREMIUM, true);
    Cupom cupom = new Cupom("PROMO10", new BigDecimal("0.10"),
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));

    return new Pedido(itens, "SP", cliente, LocalDate.of(2025, 6, 1), cupom);
  }
}
