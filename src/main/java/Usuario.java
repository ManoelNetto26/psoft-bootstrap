import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Usuário que acompanha ofertas e recebe alertas de disponibilidade e promoção. */
public final class Usuario
        implements ObservadorDisponibilidade, ObservadorPromocao {
    private final String cpf;
    private final String nome;
    private final Map<String, Produto> alertas = new LinkedHashMap<>();
    private final List<String> notificacoes = new ArrayList<>();

    public Usuario(String cpf, String nome) {
        this.cpf = validarTexto(cpf, "cpf");
        this.nome = validarTexto(nome, "nome");
    }

    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public void adicionarAlerta(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("produto não pode ser nulo");
        }
        Produto alertaExistente = alertas.get(produto.getId());
        if (alertaExistente != null && alertaExistente != produto) {
            throw new IllegalArgumentException("já existe um alerta para esse id de produto");
        }
        if (alertaExistente == null) {
            alertas.put(produto.getId(), produto);
            produto.inscreverObservadorDisponibilidade(this);
            produto.inscreverObservadorPromocao(this);
        }
    }

    public boolean removerAlerta(String idProduto) {
        Produto produto = alertas.remove(validarTexto(idProduto, "id do produto"));
        if (produto == null) {
            return false;
        }
        produto.removerObservadorDisponibilidade(this);
        produto.removerObservadorPromocao(this);
        return true;
    }

    public List<Produto> getAlertas() {
        return Collections.unmodifiableList(new ArrayList<>(alertas.values()));
    }

    public List<String> getNotificacoes() {
        return Collections.unmodifiableList(new ArrayList<>(notificacoes));
    }

    @Override
    public void produtoFicouDisponivel(Produto produto) {
        if (alertas.containsKey(produto.getId())) {
            notificacoes.add("Disponível: " + produto.getNome() + " em "
                    + produto.getLoja() + " — " + produto.getLink());
        }
    }

    @Override
    public void produtoEntrouEmPromocao(Produto produto, String codigoPromocional) {
        if (alertas.containsKey(produto.getId())) {
            notificacoes.add("Promoção: " + produto.getNome() + " em "
                    + produto.getLoja() + " — " + produto.getLink()
                    + " — código: " + codigoPromocional);
        }
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return valor.trim();
    }
}
