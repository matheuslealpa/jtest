# Motor de Precificacao

Projeto Java com Maven para um motor de precificacao de pedidos de e-commerce. O foco esta em funcoes puras, dados imutaveis e testes objetivos e completos.

## Contexto
O motor calcula o resumo financeiro de um pedido a partir de regras combinadas:
- Subtotal por itens.
- Descontos por volume, tipo de cliente, primeira compra e cupom.
- Limite de desconto total em 15%.
- Frete por regiao com isencao acima de R$ 300,00.
- Imposto por UF aplicado sobre a base com desconto.

## Estrutura
- `src/main/java/br/com/jtest/precificacao` modelos imutaveis e funcoes puras.
- `src/test/java/br/com/jtest/precificacao` testes com JUnit 5 e AssertJ.

## Como executar os testes
```
mvn test
```
