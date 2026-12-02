import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Oferta de um produto em uma loja online. Cada oferta publica eventos de
 * disponibilidade e promoção para seus observadores.
 */
public final class Produto {
    private final String id;
    private final String nome;
    private final String categoria;
    private final String loja;
    private final String link;
    private final Map<String, Double> fretesPorRegiao = new LinkedHashMap<>();
    private final Set<ObservadorDisponibilidade> observadoresDisponibilidade =
            new LinkedHashSet<>();
    private final Set<ObservadorPromocao> observadoresPromocao = new LinkedHashSet<>();

    private double preco;
    private boolean disponivel;
    private String codigoPromocional;

    public Produto(String id, String nome, String categoria, String loja, String link,
                   double preco, boolean disponivel) {
        this.id = validarTexto(id, "id");
        this.nome = validarTexto(nome, "nome");
        this.categoria = validarTexto(categoria, "categoria");
        this.loja = validarTexto(loja, "loja");
        this.link = validarTexto(link, "link");
        this.preco = validarPreco(preco);
        this.disponivel = disponivel;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getLoja() {
        return loja;
    }

    public String getLink() {
        return link;
    }

    public double getPreco() {
        return preco;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public String getCodigoPromocional() {
        return codigoPromocional;
    }

    public void definirFrete(String regiao, double valor) {
        String regiaoValidada = validarTexto(regiao, "região");
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException("frete deve ser finito e não negativo");
        }
        fretesPorRegiao.put(regiaoValidada, valor);
    }

    /** Retorna null quando a loja não oferece entrega para a região. */
    public Double consultarFrete(String regiao) {
        return fretesPorRegiao.get(validarTexto(regiao, "região"));
    }

    public Map<String, Double> getFretesPorRegiao() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(fretesPorRegiao));
    }

    /**
     * Notifica apenas na transição de indisponível para disponível.
     */
    public void definirDisponibilidade(boolean novaDisponibilidade) {
        boolean passouAEstarDisponivel = !disponivel && novaDisponibilidade;
        disponivel = novaDisponibilidade;
        if (passouAEstarDisponivel) {
            for (ObservadorDisponibilidade observador
                    : new ArrayList<>(observadoresDisponibilidade)) {
                observador.produtoFicouDisponivel(this);
            }
        }
    }

    /**
     * Registra o preço promocional e notifica os observadores com o código da loja.
     */
    public void aplicarPromocao(double precoPromocional, String codigoPromocional) {
        if (!Double.isFinite(precoPromocional) || precoPromocional < 0
                || precoPromocional >= preco) {
            throw new IllegalArgumentException("preço promocional deve ser menor que o atual");
        }
        String codigoValidado = validarTexto(codigoPromocional, "código promocional");
        preco = precoPromocional;
        this.codigoPromocional = codigoValidado;
        for (ObservadorPromocao observador : new ArrayList<>(observadoresPromocao)) {
            observador.produtoEntrouEmPromocao(this, codigoValidado);
        }
    }

    public void inscreverObservadorDisponibilidade(ObservadorDisponibilidade observador) {
        if (observador == null) {
            throw new IllegalArgumentException("observador não pode ser nulo");
        }
        observadoresDisponibilidade.add(observador);
    }

    public void removerObservadorDisponibilidade(ObservadorDisponibilidade observador) {
        observadoresDisponibilidade.remove(observador);
    }

    public void inscreverObservadorPromocao(ObservadorPromocao observador) {
        if (observador == null) {
            throw new IllegalArgumentException("observador não pode ser nulo");
        }
        observadoresPromocao.add(observador);
    }

    public void removerObservadorPromocao(ObservadorPromocao observador) {
        observadoresPromocao.remove(observador);
    }

    public List<ObservadorDisponibilidade> getObservadoresDisponibilidade() {
        return Collections.unmodifiableList(
                new ArrayList<>(observadoresDisponibilidade));
    }

    public List<ObservadorPromocao> getObservadoresPromocao() {
        return Collections.unmodifiableList(new ArrayList<>(observadoresPromocao));
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return valor.trim();
    }

    private static double validarPreco(double valor) {
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException("preço deve ser finito e não negativo");
        }
        return valor;
    }
}
