import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Recalcula a oferta de frete mais barata por produto e região. */
public final class AgenteLogistica implements ObservadorDisponibilidade {
    private final String id;
    private final Set<String> regioes = new LinkedHashSet<>();
    private final Map<String, Produto> produtosMonitorados = new LinkedHashMap<>();
    private final Map<String, Map<String, Produto>> melhoresOpcoes = new LinkedHashMap<>();

    public AgenteLogistica(String id, Collection<String> regioes) {
        this.id = validarTexto(id, "id");
        if (regioes == null || regioes.isEmpty()) {
            throw new IllegalArgumentException("o agente deve monitorar ao menos uma região");
        }
        for (String regiao : regioes) {
            this.regioes.add(validarTexto(regiao, "região"));
        }
    }

    public String getId() {
        return id;
    }

    public Set<String> getRegioes() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(regioes));
    }

    public void monitorarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("produto não pode ser nulo");
        }
        Produto existente = produtosMonitorados.get(produto.getId());
        if (existente != null && existente != produto) {
            throw new IllegalArgumentException("já existe um produto monitorado com esse id");
        }
        if (existente == null) {
            produtosMonitorados.put(produto.getId(), produto);
            produto.inscreverObservadorDisponibilidade(this);
        }
        recalcularMelhoresOpcoes();
    }

    public boolean pararDeMonitorarProduto(String idProduto) {
        Produto produto = produtosMonitorados.remove(validarTexto(idProduto, "id do produto"));
        if (produto == null) {
            return false;
        }
        produto.removerObservadorDisponibilidade(this);
        recalcularMelhoresOpcoes();
        return true;
    }

    public Produto consultarMelhorFrete(String nomeProduto, String regiao) {
        Map<String, Produto> porRegiao =
                melhoresOpcoes.get(normalizar(nomeProduto));
        return porRegiao == null ? null : porRegiao.get(normalizar(regiao));
    }

    public List<Produto> getProdutosMonitorados() {
        return Collections.unmodifiableList(
                new ArrayList<>(produtosMonitorados.values()));
    }

    @Override
    public void produtoFicouDisponivel(Produto produto) {
        if (produtosMonitorados.containsKey(produto.getId())) {
            recalcularMelhoresOpcoes();
        }
    }

    private void recalcularMelhoresOpcoes() {
        melhoresOpcoes.clear();
        Map<String, Map<String, Double>> menoresFretes = new LinkedHashMap<>();

        for (Produto produto : produtosMonitorados.values()) {
            if (!produto.isDisponivel()) {
                continue;
            }
            String chaveProduto = normalizar(produto.getNome());
            Map<String, Produto> melhoresPorRegiao =
                    melhoresOpcoes.computeIfAbsent(chaveProduto, k -> new LinkedHashMap<>());
            Map<String, Double> menorFretePorRegiao =
                    menoresFretes.computeIfAbsent(chaveProduto, k -> new LinkedHashMap<>());

            for (String regiao : regioes) {
                Double frete = produto.consultarFrete(regiao);
                if (frete == null) {
                    continue;
                }
                String chaveRegiao = normalizar(regiao);
                Double menorFrete = menorFretePorRegiao.get(chaveRegiao);
                if (menorFrete == null || frete < menorFrete) {
                    menorFretePorRegiao.put(chaveRegiao, frete);
                    melhoresPorRegiao.put(chaveRegiao, produto);
                }
            }
        }
    }

    private static String normalizar(String valor) {
        return validarTexto(valor, "valor").toLowerCase(Locale.ROOT);
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return valor.trim();
    }
}
