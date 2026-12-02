import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Testes executáveis da atividade 7, sem dependências externas. */
public final class Atividade7Test {
    private int verificacoes;

    public static void main(String[] args) {
        new Atividade7Test().executar();
    }

    private void executar() {
        usuarioRecebeAlertasDeDisponibilidadeEPromocao();
        agenteLogisticaCalculaFretePorRegiao();
        agenteRecomendacaoAtualizaCategoriaEmPromocao();
        siteComparaOfertasDisponiveis();
        validacoesProtegemOFluxo();
        System.out.println("Atividade7Test: " + verificacoes + " verificações passaram.");
    }

    private void usuarioRecebeAlertasDeDisponibilidadeEPromocao() {
        Produto produto = oferta("P-1", "Teclado", "Periféricos", "Loja A", 100.0, false);
        Usuario usuario = new Usuario("12345678900", "Ana");
        usuario.adicionarAlerta(produto);
        usuario.adicionarAlerta(produto);

        produto.definirDisponibilidade(true);
        verificar(usuario.getNotificacoes().size() == 1,
                "uma transição para disponível deve gerar uma notificação");
        verificar(usuario.getNotificacoes().get(0).contains(produto.getLink()),
                "alerta de disponibilidade deve incluir o link da loja");

        produto.definirDisponibilidade(true);
        verificar(usuario.getNotificacoes().size() == 1,
                "repetir o estado disponível não deve duplicar o alerta");

        produto.aplicarPromocao(80.0, "TECLADO20");
        verificar(usuario.getNotificacoes().size() == 2,
                "usuário inscrito deve receber alerta de promoção");
        verificar(usuario.getNotificacoes().get(1).contains("TECLADO20"),
                "alerta de promoção deve incluir o código promocional");
        verificar(usuario.getNotificacoes().get(1).contains(produto.getLink()),
                "alerta de promoção deve incluir o link da loja");

        verificar(usuario.removerAlerta(produto.getId()),
                "usuário deve conseguir remover um alerta");
        produto.aplicarPromocao(70.0, "TECLADO30");
        verificar(usuario.getNotificacoes().size() == 2,
                "produto removido dos alertas não deve notificar o usuário");
    }

    private void agenteLogisticaCalculaFretePorRegiao() {
        AgenteLogistica agente = new AgenteLogistica(
                "LOG-1", Arrays.asList("Campina Grande", "João Pessoa"));
        Produto ofertaA = oferta("A", "Monitor", "Informática", "Loja A", 500.0, false);
        Produto ofertaB = oferta("B", "Monitor", "Informática", "Loja B", 520.0, false);
        ofertaA.definirFrete("Campina Grande", 10.0);
        ofertaA.definirFrete("João Pessoa", 45.0);
        ofertaB.definirFrete("Campina Grande", 20.0);
        ofertaB.definirFrete("João Pessoa", 12.0);
        agente.monitorarProduto(ofertaA);
        agente.monitorarProduto(ofertaB);

        verificar(agente.consultarMelhorFrete("Monitor", "Campina Grande") == null,
                "ofertas indisponíveis não devem ser consideradas");
        ofertaA.definirDisponibilidade(true);
        ofertaB.definirDisponibilidade(true);
        verificar(agente.consultarMelhorFrete("Monitor", "Campina Grande") == ofertaA,
                "agente deve escolher o menor frete em Campina Grande");
        verificar(agente.consultarMelhorFrete("Monitor", "João Pessoa") == ofertaB,
                "agente deve escolher a melhor loja para cada região");

        agente.pararDeMonitorarProduto(ofertaB.getId());
        verificar(agente.consultarMelhorFrete("Monitor", "João Pessoa") == ofertaA,
                "ao remover uma oferta monitorada, a comparação deve ser recalculada");
    }

    private void agenteRecomendacaoAtualizaCategoriaEmPromocao() {
        AgenteRecomendacao agente = new AgenteRecomendacao("REC-1");
        Produto produto = oferta("P-2", "Webcam", "Acessórios", "Loja B", 200.0, true);
        agente.monitorarProduto(produto);

        verificar(agente.getProdutosRecomendados("Acessórios").isEmpty(),
                "produto sem promoção ainda não deve entrar na lista de recomendações");
        produto.aplicarPromocao(150.0, "WEBCAM25");
        List<Produto> recomendados = agente.getProdutosRecomendados("Acessórios");
        verificar(recomendados.size() == 1 && recomendados.get(0) == produto,
                "promoção deve incluir o produto na categoria correspondente");
        verificar(agente.getProdutosRecomendados("Informática").isEmpty(),
                "produto não deve aparecer em outra categoria");
    }

    private void siteComparaOfertasDisponiveis() {
        AgenteLogistica agenteLogistica = new AgenteLogistica(
                "LOG-2", Collections.singletonList("Recife"));
        AgenteRecomendacao agenteRecomendacao = new AgenteRecomendacao("REC-2");
        SiteController site = new SiteController(agenteLogistica, agenteRecomendacao);

        Produto ofertaA = oferta("FONE-A", "Fone", "Áudio", "Loja A", 250.0, true);
        Produto ofertaB = oferta("FONE-B", "Fone", "Áudio", "Loja B", 280.0, true);
        ofertaA.definirFrete("Recife", 30.0);
        ofertaB.definirFrete("Recife", 10.0);
        site.cadastrarProduto(ofertaA);
        site.cadastrarProduto(ofertaB);

        verificar(site.pesquisarOfertas("fone").size() == 2,
                "pesquisa deve encontrar ofertas por nome sem diferenciar caixa");
        verificar(site.consultarMelhorPreco("Fone") == ofertaA,
                "site deve encontrar a oferta disponível de menor preço");
        verificar(site.consultarMelhorFrete("Fone", "Recife") == ofertaB,
                "site deve consultar a melhor opção de frete do agente");

        Usuario usuario = new Usuario("98765432100", "Bruno");
        site.cadastrarUsuario(usuario);
        site.adicionarAlerta(usuario.getCpf(), ofertaB.getId());
        site.aplicarPromocao(ofertaB.getId(), 220.0, "FONE60");
        verificar(usuario.getNotificacoes().size() == 1,
                "controller deve propagar promoção aos usuários inscritos");
        verificar(agenteRecomendacao.getProdutosRecomendados("Áudio").contains(ofertaB),
                "controller deve cadastrar ofertas no agente de recomendação");

        verificar(site.listarProdutos().size() == 2,
                "catálogo deve listar as ofertas cadastradas");
    }

    private void validacoesProtegemOFluxo() {
        Produto produto = oferta("P-3", "Mouse", "Periféricos", "Loja A", 50.0, false);
        esperarExcecao(IllegalArgumentException.class,
                () -> produto.aplicarPromocao(60.0, "CODIGO"));
        esperarExcecao(IllegalArgumentException.class,
                () -> produto.aplicarPromocao(40.0, " "));
        esperarExcecao(IllegalArgumentException.class,
                () -> produto.definirFrete("Recife", -1.0));

        SiteController site = new SiteController(
                new AgenteLogistica("LOG-3", Collections.singletonList("Recife")),
                new AgenteRecomendacao("REC-3"));
        site.cadastrarProduto(produto);
        esperarExcecao(IllegalStateException.class,
                () -> site.consultarMelhorPreco("Mouse"));
        esperarExcecao(IllegalArgumentException.class,
                () -> site.buscarProduto("inexistente"));
    }

    private static Produto oferta(String id, String nome, String categoria,
                                  String loja, double preco, boolean disponivel) {
        return new Produto(id, nome, categoria, loja,
                "https://loja.example/" + id, preco, disponivel);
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
}
