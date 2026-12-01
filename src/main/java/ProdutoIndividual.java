/**
 * Implementação comum dos dados compartilhados por produtos individuais.
 */
public abstract class ProdutoIndividual implements Produto {
    private final String nome;
    private final String descricao;
    private final double preco;

    protected ProdutoIndividual(String nome, String descricao, double preco) {
        this.nome = validarTexto(nome, "nome");
        this.descricao = validarTexto(descricao, "descrição");
        this.preco = validarPreco(preco);
    }

    @Override
    public final String getNome() {
        return nome;
    }

    @Override
    public final String getDescricao() {
        return descricao;
    }

    @Override
    public final double getPreco() {
        return preco;
    }

    static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return valor.trim();
    }

    static double validarPreco(double preco) {
        if (!Double.isFinite(preco) || preco < 0) {
            throw new IllegalArgumentException("preço deve ser finito e não negativo");
        }
        return preco;
    }
}
