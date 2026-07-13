package grafos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Grafo {

    private static final int MAX_VERTICES = 20;

    private ArrayList<Vertice> vertices;
    private int[][] matrizAdjacencia;

    public Grafo() {
        vertices = new ArrayList<>();
        matrizAdjacencia = new int[MAX_VERTICES][MAX_VERTICES];

        inicializarGrafo();
    }

    private void inicializarGrafo() {

        // Vértices (pontos turísticos)
        vertices.add(new Vertice("Lençóis Maranhenses"));
        vertices.add(new Vertice("Chapada das Mesas"));
        vertices.add(new Vertice("Centro Histórico"));
        vertices.add(new Vertice("Alcântara"));
        vertices.add(new Vertice("Delta das Américas"));
        vertices.add(new Vertice("Cachoeira do Itapecuru"));

        adicionarAresta("Lençóis Maranhenses", "Centro Histórico");
        adicionarAresta("Lençóis Maranhenses", "Delta das Américas");
        adicionarAresta("Centro Histórico", "Alcântara");
        adicionarAresta("Centro Histórico", "Cachoeira do Itapecuru");
        adicionarAresta("Cachoeira do Itapecuru", "Chapada das Mesas");
        adicionarAresta("Alcântara", "Delta das Américas");
    }


    public void carregarGrafoPadrao() {
        limparGrafo();
        inicializarGrafo();
    }


    public void limparGrafo() {
        vertices.clear();
        matrizAdjacencia = new int[MAX_VERTICES][MAX_VERTICES];
    }


    public void adicionarVertice(String nome) throws IllegalArgumentException {

        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do nó não pode estar vazio.");
        }

        if (vertices.size() >= MAX_VERTICES) {
            throw new IllegalArgumentException("Número máximo de nós (" + MAX_VERTICES + ") atingido.");
        }

        if (buscarIndice(nome.trim()) != -1) {
            throw new IllegalArgumentException("O nó \"" + nome.trim() + "\" já existe no grafo.");
        }

        vertices.add(new Vertice(nome.trim()));
    }


    public void adicionarArestaPublica(String origem, String destino) throws VerticeNaoEncontradoException {

        if (origem == null || origem.trim().isEmpty() || destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("Selecione os dois nós para criar a aresta.");
        }

        if (!existeVertice(origem)) {
            throw new VerticeNaoEncontradoException("O nó \"" + origem + "\" não existe no grafo.");
        }

        if (!existeVertice(destino)) {
            throw new VerticeNaoEncontradoException("O nó \"" + destino + "\" não existe no grafo.");
        }

        if (origem.equals(destino)) {
            throw new IllegalArgumentException("Não é possível ligar um nó a ele mesmo.");
        }

        adicionarAresta(origem, destino);

        System.out.println("\n===== MATRIZ ATUAL DO GRAFO =====");
        mostrarMatriz();
    }

    private void adicionarAresta(String origem, String destino) {

        int indiceOrigem = -1;
        int indiceDestino = -1;

        for (int i = 0; i < vertices.size(); i++) {

            if (vertices.get(i).getNome().equals(origem)) {
                indiceOrigem = i;
            }

            if (vertices.get(i).getNome().equals(destino)) {
                indiceDestino = i;
            }
        }

        if (indiceOrigem != -1 && indiceDestino != -1) {
            matrizAdjacencia[indiceOrigem][indiceDestino] = 1;
            matrizAdjacencia[indiceDestino][indiceOrigem] = 1;
        }
    }

    private int buscarIndice(String nome) {

        for (int i = 0; i < vertices.size(); i++) {
            if (vertices.get(i).getNome().equals(nome)) {
                return i;
            }
        }

        return -1;
    }

    public boolean existeVertice(String nome) {
        return buscarIndice(nome) != -1;
    }

    // ===================== CONSULTAS PARA A INTERFACE =====================

    // [IA] Método sugerido por IA (Claude) para expor a lista de nomes de vértices à interface.
    public List<String> getNomesVertices() {
        List<String> nomes = new ArrayList<>();
        for (Vertice v : vertices) {
            nomes.add(v.getNome());
        }
        return nomes;
    }


    // [IA] Método sugerido por IA (Claude) para expor as arestas à interface (desenho do grafo)
    public List<int[]> getArestas() {
        List<int[]> arestas = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            for (int j = i + 1; j < vertices.size(); j++) {
                if (matrizAdjacencia[i][j] == 1) {
                    arestas.add(new int[]{i, j});
                }
            }
        }
        return arestas;
    }

    public int getQuantidadeVertices() {
        return vertices.size();
    }

    // ===================== BUSCAS (TRAVESSIA COMPLETA) =====================

    // Código desenvolvido com apoio do ChatGPT (GPT-5.5).
    public String bfs(String origem) {

        int indiceOrigem = buscarIndice(origem);

        if (indiceOrigem == -1) {
            return "Ponto turístico não encontrado!";
        }

        boolean[] visitado = new boolean[vertices.size()];
        Queue<Integer> fila = new LinkedList<>();

        StringBuilder resultado = new StringBuilder();

        visitado[indiceOrigem] = true;
        fila.add(indiceOrigem);

        while (!fila.isEmpty()) {

            int atual = fila.poll();

            resultado.append(vertices.get(atual).getNome()).append("\n");

            for (int i = 0; i < vertices.size(); i++) {

                if (matrizAdjacencia[atual][i] == 1 && !visitado[i]) {
                    visitado[i] = true;
                    fila.add(i);
                }
            }
        }

        return resultado.toString();
    }

    // Código desenvolvido com apoio do ChatGPT (GPT-5.5).
    public String dfs(String origem) {

        int indiceOrigem = buscarIndice(origem);

        if (indiceOrigem == -1) {
            return "Ponto turístico não encontrado!";
        }

        boolean[] visitado = new boolean[vertices.size()];
        StringBuilder resultado = new StringBuilder();

        dfsRecursiva(indiceOrigem, visitado, resultado);

        return resultado.toString();
    }

    // Método recursivo da DFS adaptado com apoio do ChatGPT (GPT-5.5).
    private void dfsRecursiva(int atual, boolean[] visitado, StringBuilder resultado) {

        visitado[atual] = true;

        resultado.append(vertices.get(atual).getNome()).append("\n");

        for (int i = 0; i < vertices.size(); i++) {
            if (matrizAdjacencia[atual][i] == 1 && !visitado[i]) {
                dfsRecursiva(i, visitado, resultado);
            }
        }
    }

    // ===================== BUSCAS DE CAMINHO ENTRE A e B =====================

    // [IA] Método sugerido por IA (Claude): busca em largura retornando o CAMINHO
    // entre origem e destino (lista ordenada de nomes), em vez de toda a travessia.
    // Garante o caminho com o menor número de aresta
    public List<String> bfsCaminho(String origem, String destino) throws VerticeNaoEncontradoException {

        int indiceOrigem = validarEBuscarIndice(origem, "origem");
        int indiceDestino = validarEBuscarIndice(destino, "destino");

        boolean[] visitado = new boolean[vertices.size()];
        int[] anterior = new int[vertices.size()];
        Arrays.fill(anterior, -1);

        Queue<Integer> fila = new LinkedList<>();
        visitado[indiceOrigem] = true;
        fila.add(indiceOrigem);

        while (!fila.isEmpty()) {

            int atual = fila.poll();

            if (atual == indiceDestino) {
                break;
            }

            for (int i = 0; i < vertices.size(); i++) {
                if (matrizAdjacencia[atual][i] == 1 && !visitado[i]) {
                    visitado[i] = true;
                    anterior[i] = atual;
                    fila.add(i);
                }
            }
        }

        return reconstruirCaminho(indiceOrigem, indiceDestino, anterior, visitado);
    }

    // [IA] Método sugerido por IA (Claude): busca em profundidade retornando o CAMINHO
    // entre origem e destino, com backtracking quando um ramo não leva ao destino.
    public List<String> dfsCaminho(String origem, String destino) throws VerticeNaoEncontradoException {

        int indiceOrigem = validarEBuscarIndice(origem, "origem");
        int indiceDestino = validarEBuscarIndice(destino, "destino");

        boolean[] visitado = new boolean[vertices.size()];
        List<String> caminho = new ArrayList<>();

        dfsCaminhoRecursivo(indiceOrigem, indiceDestino, visitado, caminho);

        return caminho;
    }

    // [IA] Método auxiliar sugerido por IA (Claude), com backtracking (remove do
    // caminho o nó que não leva ao destino).
    private boolean dfsCaminhoRecursivo(int atual, int destino, boolean[] visitado, List<String> caminho) {

        visitado[atual] = true;
        caminho.add(vertices.get(atual).getNome());

        if (atual == destino) {
            return true;
        }

        for (int i = 0; i < vertices.size(); i++) {
            if (matrizAdjacencia[atual][i] == 1 && !visitado[i]) {
                if (dfsCaminhoRecursivo(i, destino, visitado, caminho)) {
                    return true;
                }
            }
        }

        // backtrack: esse nó não leva ao destino, remove do caminho
        caminho.remove(caminho.size() - 1);
        return false;
    }

    private List<String> reconstruirCaminho(int origem, int destino, int[] anterior, boolean[] visitado) {

        List<String> caminho = new ArrayList<>();

        if (!visitado[destino]) {
            return caminho; // caminho vazio = não existe rota até o destino
        }

        int atual = destino;
        while (atual != -1) {
            caminho.add(0, vertices.get(atual).getNome());
            if (atual == origem) {
                break;
            }
            atual = anterior[atual];
        }

        return caminho;
    }

    private int validarEBuscarIndice(String nome, String papel) throws VerticeNaoEncontradoException {

        if (nome == null || nome.trim().isEmpty()) {
            throw new VerticeNaoEncontradoException("O nó de " + papel + " não pode estar vazio.");
        }

        int indice = buscarIndice(nome);

        if (indice == -1) {
            throw new VerticeNaoEncontradoException("O nó de " + papel + " \"" + nome + "\" não existe no grafo.");
        }

        return indice;
    }

    public void mostrarMatriz() {

        System.out.println("Matriz de Adjacência:");

        for (int i = 0; i < vertices.size(); i++) {
            for (int j = 0; j < vertices.size(); j++) {
                System.out.print(matrizAdjacencia[i][j] + " ");
            }
            System.out.println();
        }
    }
}
