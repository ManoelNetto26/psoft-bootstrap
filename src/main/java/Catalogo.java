import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Cadastro e operações de consulta da loja virtual. */
public final class Catalogo {
    private final Map<String, Produto> produtos = new LinkedHashMap<>();

    /** Cadastra um produto individual ou um kit. */
    public void cadastrarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("produto não pode ser nulo");
        }
        String chave = normalizarNome(produto.getNome());
        if (produtos.containsKey(chave)) {
            throw new IllegalArgumentException(
                    "já existe um produto com o nome " + produto.getNome());
        }
        produtos.put(chave, produto);
    }

    /** Alias explícito para o cadastro de kits no catálogo. */
    public void cadastrarKit(Kit kit) {
        cadastrarProduto(kit);
    }

    public Produto consultarProduto(String nome) {
        Produto produto = produtos.get(normalizarNome(nome));
        if (produto == null) {
            throw new IllegalArgumentException("produto não encontrado: " + nome);
        }
        return produto;
    }

    /** Consulta o preço de qualquer elemento do catálogo. */
    public double consultarPreco(String nome) {
        return consultarProduto(nome).getPreco();
    }

    /** Consulta o preço, garantindo que o elemento informado seja um kit. */
    public double consultarPrecoKit(String nome) {
        return buscarKit(nome).getPreco();
    }

    /** Consulta os componentes diretos de um kit. */
    public List<Produto> consultarComposicaoKit(String nome) {
        return buscarKit(nome).getProdutos();
    }

    /** Retorna uma cópia não modificável dos itens cadastrados. */
    public Collection<Produto> listarProdutos() {
        return Collections.unmodifiableList(new ArrayList<>(produtos.values()));
    }

    private Kit buscarKit(String nome) {
        Produto produto = consultarProduto(nome);
        if (!(produto instanceof Kit)) {
            throw new IllegalArgumentException("o produto informado não é um kit: " + nome);
        }
        return (Kit) produto;
    }

    private static String normalizarNome(String nome) {
        return ProdutoIndividual.validarTexto(nome, "nome").toLowerCase(Locale.ROOT);
    }
}
