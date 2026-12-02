import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Atualiza recomendações por categoria quando uma oferta entra em promoção. */
public final class AgenteRecomendacao implements ObservadorPromocao {
    private final String id;
    private final Map<String, Produto> produtosMonitorados = new LinkedHashMap<>();
    private final Map<String, Map<String, Produto>> recomendacoesPorCategoria =
            new LinkedHashMap<>();

    public AgenteRecomendacao(String id) {
        this.id = validarTexto(id, "id");
    }

    public String getId() {
        return id;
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
            produto.inscreverObservadorPromocao(this);
        }
    }

    public boolean pararDeMonitorarProduto(String idProduto) {
        Produto produto = produtosMonitorados.remove(validarTexto(idProduto, "id do produto"));
        if (produto == null) {
            return false;
        }
        produto.removerObservadorPromocao(this);
        return true;
    }

    public List<Produto> getProdutosRecomendados(String categoria) {
        Map<String, Produto> produtos =
                recomendacoesPorCategoria.get(normalizar(categoria));
        if (produtos == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(produtos.values()));
    }

    @Override
    public void produtoEntrouEmPromocao(Produto produto, String codigoPromocional) {
        if (!produtosMonitorados.containsKey(produto.getId())) {
            return;
        }
        String categoria = normalizar(produto.getCategoria());
        recomendacoesPorCategoria
                .computeIfAbsent(categoria, k -> new LinkedHashMap<>())
                .put(produto.getId(), produto);
    }

    private static String normalizar(String valor) {
        return validarTexto(valor, "valor").toLowerCase(java.util.Locale.ROOT);
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return valor.trim();
    }
}
