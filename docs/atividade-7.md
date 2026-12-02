# Atividade 7 — Monitoramento de ofertas

## Modelo corrigido

```mermaid
classDiagram
    class Produto {
        -id String
        -nome String
        -categoria String
        -loja String
        -link String
        -preco double
        -disponivel boolean
        -fretesPorRegiao Map~String, Double~
        +definirDisponibilidade(boolean) void
        +aplicarPromocao(double, String) void
        +inscreverObservadorDisponibilidade(ObservadorDisponibilidade) void
        +inscreverObservadorPromocao(ObservadorPromocao) void
    }

    class ObservadorDisponibilidade {
        <<interface>>
        +produtoFicouDisponivel(Produto) void
    }

    class ObservadorPromocao {
        <<interface>>
        +produtoEntrouEmPromocao(Produto, String) void
    }

    class Usuario {
        -cpf String
        -nome String
        -alertas Map~String, Produto~
        -notificacoes List~String~
        +adicionarAlerta(Produto) void
        +removerAlerta(String) boolean
    }

    class AgenteLogistica {
        -regioes Set~String~
        -produtosMonitorados Map~String, Produto~
        -melhoresOpcoes Map
        +monitorarProduto(Produto) void
        +consultarMelhorFrete(String, String) Produto
    }

    class AgenteRecomendacao {
        -produtosMonitorados Map~String, Produto~
        -recomendacoesPorCategoria Map
        +monitorarProduto(Produto) void
        +getProdutosRecomendados(String) List~Produto~
    }

    class SiteController {
        -produtos Map~String, Produto~
        -usuarios Map~String, Usuario~
        +cadastrarProduto(Produto) void
        +adicionarAlerta(String, String) void
        +consultarMelhorPreco(String) Produto
        +consultarMelhorFrete(String, String) Produto
    }

    Produto "0..*" --> "0..*" ObservadorDisponibilidade : notifica
    Produto "0..*" --> "0..*" ObservadorPromocao : notifica
    Usuario ..|> ObservadorDisponibilidade
    Usuario ..|> ObservadorPromocao
    AgenteLogistica ..|> ObservadorDisponibilidade
    AgenteRecomendacao ..|> ObservadorPromocao
    SiteController --> "0..*" Produto : cataloga ofertas
    SiteController --> "0..*" Usuario : registra
    SiteController --> AgenteLogistica
    SiteController --> AgenteRecomendacao
```

## Decisões e correções em relação à modelagem manuscrita

- A entidade observada é `Produto`: cada instância representa uma oferta em uma
  loja. Ofertas de mesmo nome podem representar o mesmo produto em lojas
  diferentes. Por isso há loja, link, preço, disponibilidade e frete por região.
- `Produto` publica os eventos quando uma oferta passa a disponível ou entra em
  promoção. `SiteController` mantém o catálogo e coordena consultas e alertas;
  não substitui o produto como origem da mudança.
- Os observadores ficam associados ao produto, mas não são propriedade dele.
  Portanto, a relação não usa composição forte.
- Foram separadas as interfaces dos eventos: disponibilidade e promoção. Assim,
  o agente logístico só observa disponibilidade, o agente de recomendação só
  observa promoções e o usuário observa ambos.
- As notificações recebem o produto; as notificações de promoção também recebem
  o código. O usuário usa link e código para compor a mensagem.
- O agente logístico considera ofertas disponíveis com frete cadastrado para a
  região. A recomendação é atualizada na categoria do produto promovido.

## Como executar a verificação

O repositório não possui framework de testes ou sistema de build configurado.
Com o JDK instalado, execute da raiz:

```sh
mkdir -p /tmp/psoft-atv7-classes
javac -d /tmp/psoft-atv7-classes src/main/java/*.java src/test/java/*.java
java -ea -cp /tmp/psoft-atv7-classes Atividade7Test
java -cp /tmp/psoft-atv7-classes Bootstrap
```
