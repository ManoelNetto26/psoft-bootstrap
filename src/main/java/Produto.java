/**
 * Elemento consultável do catálogo.
 *
 * Produtos individuais e kits oferecem a mesma interface para que o catálogo
 * e seus clientes não precisem conhecer cada tipo concreto.
 */
public interface Produto {
    String getNome();

    String getDescricao();

    double getPreco();
}
