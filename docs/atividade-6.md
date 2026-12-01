# Atividade 6 — Catálogo e kits

## Modelo implementado

```mermaid
classDiagram
    direction LR

    class Produto {
        <<interface>>
        +getNome() String
        +getDescricao() String
        +getPreco() double
    }

    class ProdutoIndividual {
        <<abstract>>
        -nome String
        -descricao String
        -preco double
    }

    class Livro
    class Computador
    class Acessorio

    class Kit {
        -nome String
        -descricao String
        -produtos List~Produto~
        +getPreco() double
        +adicionarProduto(Produto) void
        +removerProduto(Produto) boolean
        +getProdutos() List~Produto~
    }

    class Catalogo {
        -produtos Map~String, Produto~
        +cadastrarProduto(Produto) void
        +cadastrarKit(Kit) void
        +consultarProduto(String) Produto
        +consultarPreco(String) double
        +consultarPrecoKit(String) double
        +consultarComposicaoKit(String) List~Produto~
        +listarProdutos() Collection~Produto~
    }

    Produto <|.. ProdutoIndividual
    ProdutoIndividual <|-- Livro
    ProdutoIndividual <|-- Computador
    ProdutoIndividual <|-- Acessorio
    Produto <|.. Kit
    Kit *-- "0..*" Produto : componentes
    Catalogo --> "0..*" Produto : cadastra e consulta
```

## Decisões da implementação

- `Produto` é a abstração compartilhada por itens individuais e kits. Assim,
  clientes consultam nome, descrição e preço sem depender da classe concreta.
- `Livro`, `Computador` e `Acessorio` herdam os dados comuns de
  `ProdutoIndividual`.
- `Kit` implementa `Produto` e mantém uma lista de componentes `Produto`.
  Isso permite incluir outros kits, calcular preços em vários níveis e impede
  composições cíclicas. Cada inclusão representa uma unidade; itens repetidos
  são permitidos.
- `Catalogo` cadastra e consulta produtos e kits; ele não é um produto nem uma
  subclasse de `Produto`. Nomes no catálogo são únicos sem distinção entre
  maiúsculas e minúsculas.
- O padrão **Composite** é o único necessário para o requisito de composições.
  Singleton, State, Command e Observer não foram adicionados porque a atividade
  não exige seus comportamentos.

## Como compilar e executar

O repositório não possui um sistema de build ou framework de testes. Os testes
abaixo usam apenas o JDK:

```sh
mkdir -p /tmp/psoft-atv6-classes
javac -d /tmp/psoft-atv6-classes src/main/java/*.java src/test/java/*.java
java -ea -cp /tmp/psoft-atv6-classes Atividade6Test
java -cp /tmp/psoft-atv6-classes Bootstrap
```
