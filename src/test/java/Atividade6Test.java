import java.util.List;

/**
 * Testes executáveis sem bibliotecas externas.
 *
 * Execute com: java -ea -cp <diretorio-de-classes> Atividade6Test
 */
public final class Atividade6Test {
    private int verificacoes;

    public static void main(String[] args) {
        new Atividade6Test().executar();
    }

    private void executar() {
        produtosIndividuaisMantemSeusDados();
        kitSomaComponentesDiretosENinhados();
        kitAdicionaERemoveComponentes();
        kitNaoPermiteComposicoesCiclicas();
        catalogoCadastraEConsultaProdutos();
        catalogoAceitaNovosTiposPelaInterface();
        validacoesRejeitamDadosInvalidos();
        System.out.println("Atividade6Test: " + verificacoes + " verificações passaram.");
    }

    private void produtosIndividuaisMantemSeusDados() {
        Livro livro = new Livro("  Livro de Java  ", "Fundamentos da linguagem", 80.0);

        verificar("Livro de Java".equals(livro.getNome()), "nome deve ser normalizado");
        verificar("Fundamentos da linguagem".equals(livro.getDescricao()),
                "descrição deve ser preservada");
        verificar(livro.getPreco() == 80.0, "preço individual deve ser consultável");
    }

    private void kitSomaComponentesDiretosENinhados() {
        Livro livro = new Livro("Livro", "Livro técnico", 100.0);
        Acessorio mouse = new Acessorio("Mouse", "Mouse sem fio", 50.0);
        Computador computador = new Computador("Computador", "Notebook", 2000.0);

        Kit kitPerifericos = new Kit("Kit de periféricos", "Acessórios de informática");
        kitPerifericos.adicionarProduto(mouse);

        Kit kitCompleto = new Kit("Kit completo", "Kit promocional com itens variados");
        kitCompleto.adicionarProduto(livro);
        kitCompleto.adicionarProduto(kitPerifericos);
        kitCompleto.adicionarProduto(computador);

        verificar(kitPerifericos.getPreco() == 50.0, "kit direto deve somar seus componentes");
        verificar(kitCompleto.getPreco() == 2150.0,
                "kit deve somar recursivamente os componentes de kits internos");

        kitPerifericos.adicionarProduto(new Acessorio("Cabo", "Cabo USB", 20.0));
        verificar(kitCompleto.getPreco() == 2170.0,
                "preço deve refletir alterações na composição aninhada");
    }

    private void kitAdicionaERemoveComponentes() {
        Livro livro = new Livro("Livro", "Livro de arquitetura", 30.0);
        Kit kit = new Kit("Kit", "Kit de leitura");

        kit.adicionarProduto(livro);
        kit.adicionarProduto(livro);
        verificar(kit.getPreco() == 60.0, "itens repetidos devem contar como unidades distintas");
        verificar(kit.removerProduto(livro), "deve remover uma ocorrência do item");
        verificar(kit.getPreco() == 30.0, "remoção deve atualizar o preço");
        verificar(!kit.removerProduto(new Livro("Outro", "Não cadastrado", 10.0)),
                "remover um item ausente deve retornar false");

        List<Produto> componentes = kit.getProdutos();
        verificar(componentes.size() == 1, "a consulta deve mostrar os componentes diretos");
        esperarExcecao(UnsupportedOperationException.class,
                () -> componentes.add(new Acessorio("Capa", "Capa de livro", 5.0)));
    }

    private void kitNaoPermiteComposicoesCiclicas() {
        Kit primeiro = new Kit("Primeiro", "Kit principal");
        Kit segundo = new Kit("Segundo", "Kit interno");
        primeiro.adicionarProduto(segundo);

        esperarExcecao(IllegalArgumentException.class, () -> primeiro.adicionarProduto(primeiro));
        esperarExcecao(IllegalArgumentException.class, () -> segundo.adicionarProduto(primeiro));
    }

    private void catalogoCadastraEConsultaProdutos() {
        Catalogo catalogo = new Catalogo();
        Livro livro = new Livro("Livro", "Livro de padrões", 40.0);
        Acessorio mouse = new Acessorio("Mouse", "Mouse ergonômico", 60.0);
        Kit kit = new Kit("Kit de estudo", "Livro e mouse");
        kit.adicionarProduto(livro);
        kit.adicionarProduto(mouse);

        catalogo.cadastrarProduto(livro);
        catalogo.cadastrarProduto(mouse);
        catalogo.cadastrarKit(kit);

        verificar(catalogo.consultarPreco("livro") == 40.0,
                "consulta de preço individual deve ignorar caixa");
        verificar(catalogo.consultarPrecoKit("KIT DE ESTUDO") == 100.0,
                "catálogo deve calcular o preço do kit");
        verificar(catalogo.consultarComposicaoKit("Kit de estudo").size() == 2,
                "catálogo deve consultar a composição do kit");
        verificar(catalogo.listarProdutos().size() == 3,
                "catálogo deve listar todos os itens cadastrados");

        esperarExcecao(IllegalArgumentException.class,
                () -> catalogo.cadastrarProduto(new Livro("LIVRO", "Nome duplicado", 1.0)));
        esperarExcecao(IllegalArgumentException.class,
                () -> catalogo.consultarPreco("produto inexistente"));
        esperarExcecao(IllegalArgumentException.class,
                () -> catalogo.consultarComposicaoKit("Mouse"));
    }

    private void catalogoAceitaNovosTiposPelaInterface() {
        Catalogo catalogo = new Catalogo();
        Produto novoTipo = new ProdutoPersonalizado("Impressora 3D", "Produto de novo tipo", 900.0);

        catalogo.cadastrarProduto(novoTipo);

        verificar(catalogo.consultarProduto("Impressora 3D") == novoTipo,
                "catálogo deve aceitar tipos que implementem Produto");
        verificar(catalogo.consultarPreco("Impressora 3D") == 900.0,
                "clientes consultam novos tipos pela mesma operação");
    }

    private void validacoesRejeitamDadosInvalidos() {
        esperarExcecao(IllegalArgumentException.class, () -> new Livro(" ", "Descrição", 10.0));
        esperarExcecao(IllegalArgumentException.class, () -> new Livro("Livro", "", 10.0));
        esperarExcecao(IllegalArgumentException.class, () -> new Livro("Livro", "Descrição", -1.0));
        esperarExcecao(IllegalArgumentException.class,
                () -> new Livro("Livro", "Descrição", Double.NaN));
        esperarExcecao(IllegalArgumentException.class,
                () -> new Kit("Kit", "Descrição").adicionarProduto(null));
    }

    private void verificar(boolean condicao, String mensagem) {
        verificacoes++;
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private void esperarExcecao(Class<? extends Throwable> tipoEsperado, Runnable acao) {
        verificacoes++;
        try {
            acao.run();
        } catch (Throwable excecao) {
            if (tipoEsperado.isInstance(excecao)) {
                return;
            }
            throw new AssertionError(
                    "esperava " + tipoEsperado.getSimpleName() + ", mas recebeu "
                            + excecao.getClass().getSimpleName(),
                    excecao);
        }
        throw new AssertionError("esperava a exceção " + tipoEsperado.getSimpleName());
    }

    private static final class ProdutoPersonalizado implements Produto {
        private final String nome;
        private final String descricao;
        private final double preco;

        private ProdutoPersonalizado(String nome, String descricao, double preco) {
            this.nome = nome;
            this.descricao = descricao;
            this.preco = preco;
        }

        @Override
        public String getNome() {
            return nome;
        }

        @Override
        public String getDescricao() {
            return descricao;
        }

        @Override
        public double getPreco() {
            return preco;
        }
    }
}
