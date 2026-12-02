/** Recebe eventos de ofertas que passaram a estar disponíveis. */
public interface ObservadorDisponibilidade {
    void produtoFicouDisponivel(Produto produto);
}
