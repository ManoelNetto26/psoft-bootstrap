import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Composição de produtos. Um kit é um Produto e pode conter tanto produtos
 * individuais quanto outros kits.
 */
public final class Kit implements Produto {
    private final String nome;
    private final String descricao;
    private final List<Produto> produtos = new ArrayList<>();

    public Kit(String nome, String descricao) {
        this.nome = ProdutoIndividual.validarTexto(nome, "nome");
        this.descricao = ProdutoIndividual.validarTexto(descricao, "descrição");
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    /**
     * Calcula o preço atual pela soma dos componentes, inclusive kits aninhados.
     */
    @Override
    public double getPreco() {
        double total = 0;
        for (Produto produto : produtos) {
            total += produto.getPreco();
            if (!Double.isFinite(total)) {
                throw new ArithmeticException("o preço total do kit excede o limite numérico");
            }
        }
        return total;
    }

    /**
     * Adiciona uma ocorrência do produto. A mesma referência pode ser incluída
     * mais de uma vez, por exemplo, para representar duas unidades do item.
     */
    public void adicionarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("produto não pode ser nulo");
        }
        if (produto == this || (produto instanceof Kit
                && ((Kit) produto).contemKit(this,
                        Collections.newSetFromMap(new IdentityHashMap<Kit, Boolean>())))) {
            throw new IllegalArgumentException("a composição não pode criar um ciclo");
        }
        produtos.add(produto);
    }

    /**
     * Remove uma ocorrência do produto. Retorna false caso ele não faça parte
     * da composição.
     */
    public boolean removerProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("produto não pode ser nulo");
        }
        return produtos.remove(produto);
    }

    /** Retorna uma cópia não modificável dos componentes diretos do kit. */
    public List<Produto> getProdutos() {
        return Collections.unmodifiableList(new ArrayList<>(produtos));
    }

    private boolean contemKit(Kit procurado, Set<Kit> visitados) {
        if (!visitados.add(this)) {
            return false;
        }
        for (Produto produto : produtos) {
            if (produto == procurado) {
                return true;
            }
            if (produto instanceof Kit && ((Kit) produto).contemKit(procurado, visitados)) {
                return true;
            }
        }
        return false;
    }
}
