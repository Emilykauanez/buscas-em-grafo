package grafos;

/**
 * Exceção lançada quando um vértice informado (nó) não existe no grafo.
 * Usada para tratar entradas inválidas.
 */
public class VerticeNaoEncontradoException extends Exception {

    public VerticeNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
