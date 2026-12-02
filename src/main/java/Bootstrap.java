public class Bootstrap {

    public static void main(String[] args) {
        AgenteLogistica agenteLogistica = new AgenteLogistica(
                "LOG-01", java.util.Arrays.asList("Campina Grande", "João Pessoa"));
        AgenteRecomendacao agenteRecomendacao = new AgenteRecomendacao("REC-01");
        SiteController site = new SiteController(agenteLogistica, agenteRecomendacao);

        Usuario usuario = new Usuario("12345678900", "Ana");
        site.cadastrarUsuario(usuario);

        Produto ofertaLojaA = new Produto(
                "FONE-A", "Fone Bluetooth", "Áudio", "Loja Norte",
                "https://loja-norte.example/fone", 280.0, false);
        ofertaLojaA.definirFrete("Campina Grande", 15.0);
        ofertaLojaA.definirFrete("João Pessoa", 30.0);

        Produto ofertaLojaB = new Produto(
                "FONE-B", "Fone Bluetooth", "Áudio", "Loja Sul",
                "https://loja-sul.example/fone", 300.0, false);
        ofertaLojaB.definirFrete("Campina Grande", 25.0);
        ofertaLojaB.definirFrete("João Pessoa", 10.0);

        site.cadastrarProduto(ofertaLojaA);
        site.cadastrarProduto(ofertaLojaB);
        site.adicionarAlerta(usuario.getCpf(), ofertaLojaA.getId());
        site.adicionarAlerta(usuario.getCpf(), ofertaLojaB.getId());

        site.atualizarDisponibilidade(ofertaLojaA.getId(), true);
        site.atualizarDisponibilidade(ofertaLojaB.getId(), true);
        site.aplicarPromocao(ofertaLojaB.getId(), 240.0, "FONE20");

        System.out.println("Melhor preço: "
                + site.consultarMelhorPreco("Fone Bluetooth").getLoja());
        System.out.println("Melhor frete para Campina Grande: "
                + site.consultarMelhorFrete("Fone Bluetooth", "Campina Grande").getLoja());
        System.out.println("Melhor frete para João Pessoa: "
                + site.consultarMelhorFrete("Fone Bluetooth", "João Pessoa").getLoja());
        System.out.println("Recomendados em Áudio: "
                + agenteRecomendacao.getProdutosRecomendados("Áudio").size());
        System.out.println("Notificações de Ana:");
        for (String notificacao : usuario.getNotificacoes()) {
            System.out.println("- " + notificacao);
        }
    }
}
