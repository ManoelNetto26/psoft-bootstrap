import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Cadastro de ofertas, alertas de usuários e consultas comparativas do site. */
public final class SiteController {
    private final Map<String, Produto> produtos = new LinkedHashMap<>();
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final AgenteLogistica agenteLogistica;
    private final AgenteRecomendacao agenteRecomendacao;

    public SiteController(AgenteLogistica agenteLogistica,
                          AgenteRecomendacao agenteRecomendacao) {
        if (agenteLogistica == null || agenteRecomendacao == null) {
            throw new IllegalArgumentException("os agentes do sistema não podem ser nulos");
        }
        this.agenteLogistica = agenteLogistica;
        this.agenteRecomendacao = agenteRecomendacao;
    }

    public void cadastrarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("produto não pode ser nulo");
        }
        if (produtos.containsKey(produto.getId())) {
            throw new IllegalArgumentException(
                    "já existe uma oferta com o id " + produto.getId());
        }

        produtos.put(produto.getId(), produto);
        agenteLogistica.monitorarProduto(produto);
        agenteRecomendacao.monitorarProduto(produto);
    }

    public void cadastrarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("usuário não pode ser nulo");
        }
        if (usuarios.containsKey(usuario.getCpf())) {
            throw new IllegalArgumentException(
                    "já existe um usuário com o cpf " + usuario.getCpf());
        }
        usuarios.put(usuario.getCpf(), usuario);
    }

    public void adicionarAlerta(String cpfUsuario, String idProduto) {
        buscarUsuario(cpfUsuario).adicionarAlerta(buscarProduto(idProduto));
    }

    public boolean removerAlerta(String cpfUsuario, String idProduto) {
        return buscarUsuario(cpfUsuario).removerAlerta(idProduto);
    }

    public void atualizarDisponibilidade(String idProduto, boolean disponivel) {
        buscarProduto(idProduto).definirDisponibilidade(disponivel);
    }

    public void aplicarPromocao(String idProduto, double preco, String codigoPromocional) {
        buscarProduto(idProduto).aplicarPromocao(preco, codigoPromocional);
    }

    public List<Produto> pesquisarOfertas(String nomeProduto) {
        String nomeNormalizado = normalizar(nomeProduto, "nome do produto");
        List<Produto> resultado = new ArrayList<>();
        for (Produto produto : produtos.values()) {
            if (normalizar(produto.getNome(), "nome do produto").equals(nomeNormalizado)) {
                resultado.add(produto);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    /** Consulta a oferta de menor preço entre as que estão disponíveis. */
    public Produto consultarMelhorPreco(String nomeProduto) {
        Produto melhorOferta = null;
        for (Produto produto : pesquisarOfertas(nomeProduto)) {
            if (produto.isDisponivel()
                    && (melhorOferta == null || produto.getPreco() < melhorOferta.getPreco())) {
                melhorOferta = produto;
            }
        }
        if (melhorOferta == null) {
            throw new IllegalStateException(
                    "não há ofertas disponíveis para " + nomeProduto);
        }
        return melhorOferta;
    }

    /** Consulta a oferta com menor frete para o produto e região informados. */
    public Produto consultarMelhorFrete(String nomeProduto, String regiao) {
        Produto melhorOferta =
                agenteLogistica.consultarMelhorFrete(nomeProduto, regiao);
        if (melhorOferta == null) {
            throw new IllegalStateException(
                    "não há oferta disponível com entrega para " + regiao);
        }
        return melhorOferta;
    }

    public Collection<Produto> listarProdutos() {
        return Collections.unmodifiableList(new ArrayList<>(produtos.values()));
    }

    public Collection<Usuario> listarUsuarios() {
        return Collections.unmodifiableList(new ArrayList<>(usuarios.values()));
    }

    public Produto buscarProduto(String idProduto) {
        Produto produto = produtos.get(validarTexto(idProduto, "id do produto"));
        if (produto == null) {
            throw new IllegalArgumentException("produto não encontrado: " + idProduto);
        }
        return produto;
    }

    private Usuario buscarUsuario(String cpf) {
        Usuario usuario = usuarios.get(validarTexto(cpf, "cpf"));
        if (usuario == null) {
            throw new IllegalArgumentException("usuário não encontrado: " + cpf);
        }
        return usuario;
    }

    private static String normalizar(String valor, String campo) {
        return validarTexto(valor, campo).toLowerCase(Locale.ROOT);
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return valor.trim();
    }
}
