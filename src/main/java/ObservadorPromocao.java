/** Recebe eventos de ofertas que entraram em promoção. */
public interface ObservadorPromocao {
    void produtoEntrouEmPromocao(Produto produto, String codigoPromocional);
}
