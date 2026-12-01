public class Bootstrap {

    public static void main(String[] args) {
        Livro livro = new Livro("Padrões de Projeto",
                "Livro sobre modelagem e padrões orientados a objetos", 120.0);
        Computador computador = new Computador("Notebook",
                "Computador portátil", 3200.0);
        Acessorio mouse = new Acessorio("Mouse sem fio",
                "Acessório para computador", 90.0);

        Kit kitAcessorios = new Kit("Kit de acessórios", "Acessórios para o notebook");
        kitAcessorios.adicionarProduto(mouse);

        Kit kitEstudo = new Kit("Kit de estudo", "Livro, notebook e acessórios");
        kitEstudo.adicionarProduto(livro);
        kitEstudo.adicionarProduto(computador);
        kitEstudo.adicionarProduto(kitAcessorios);

        Catalogo catalogo = new Catalogo();
        catalogo.cadastrarProduto(livro);
        catalogo.cadastrarProduto(computador);
        catalogo.cadastrarProduto(mouse);
        catalogo.cadastrarKit(kitAcessorios);
        catalogo.cadastrarKit(kitEstudo);

        System.out.println("Catálogo da loja:");
        for (Produto produto : catalogo.listarProdutos()) {
            System.out.printf("- %s: R$ %.2f%n", produto.getNome(), produto.getPreco());
        }

        System.out.println("Composição do kit de estudo:");
        for (Produto produto : catalogo.consultarComposicaoKit("Kit de estudo")) {
            System.out.printf("- %s: R$ %.2f%n", produto.getNome(), produto.getPreco());
        }
        System.out.printf("Preço total: R$ %.2f%n",
                catalogo.consultarPrecoKit("Kit de estudo"));
    }
}
