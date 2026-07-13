package grafos;

/*
 * [IA] Classe gerada com apoio da IA Claude (Anthropic).
 * Implementa a interface gráfica em Swing: montar/carregar o grafo,
 * selecionar os nós A e B, executar BFS e DFS, e exibir os caminhos
 * resultantes (inclusive visualização gráfica do grafo com destaque
 * do caminho encontrado). Toda a lógica de busca em si está na classe
 * Grafo — esta classe apenas consome os métodos públicos dela.
 */

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.List;

public class GrafoGUI extends JFrame {

    private Grafo grafo;

    private JComboBox<String> comboOrigemAresta;
    private JComboBox<String> comboDestinoAresta;
    private JTextField campoNovoVertice;

    private JComboBox<String> comboNoA;
    private JComboBox<String> comboNoB;

    private JTextArea areaResultadoBFS;
    private JTextArea areaResultadoDFS;

    private PainelGrafo painelGrafo;

    public GrafoGUI() {
        grafo = new Grafo();

        setTitle("Interface de Grafo Não Direcionado - Busca em Largura e Profundidade");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(criarPainelSuperior(), BorderLayout.NORTH);
        add(criarPainelCentral(), BorderLayout.CENTER);
        add(criarPainelBusca(), BorderLayout.SOUTH);

        atualizarCombos();
        painelGrafo.repaint();
    }

    // ===================== PAINEL SUPERIOR: MONTAR / CARREGAR GRAFO =====================

    private JPanel criarPainelSuperior() {

        JPanel painel = new JPanel();
        painel.setLayout(new GridLayout(2, 1, 5, 5));
        painel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Montar ou Carregar Grafo",
                TitledBorder.LEFT, TitledBorder.TOP));

        // Linha 1: carregar padrão / grafo vazio / adicionar vértice
        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        JButton btnCarregarPadrao = new JButton("Carregar Grafo Padrão");
        btnCarregarPadrao.addActionListener(e -> {
            grafo.carregarGrafoPadrao();
            atualizarCombos();
            limparResultados();
            painelGrafo.repaint();
        });

        JButton btnNovoGrafo = new JButton("Novo Grafo Vazio");
        btnNovoGrafo.addActionListener(e -> {
            int confirmacao = JOptionPane.showConfirmDialog(this,
                    "Isso vai apagar o grafo atual. Deseja continuar?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirmacao == JOptionPane.YES_OPTION) {
                grafo.limparGrafo();
                atualizarCombos();
                limparResultados();
                painelGrafo.repaint();
            }
        });

        campoNovoVertice = new JTextField(15);
        JButton btnAdicionarVertice = new JButton("Adicionar Nó");
        btnAdicionarVertice.addActionListener(e -> adicionarVertice());

        linha1.add(btnCarregarPadrao);
        linha1.add(btnNovoGrafo);
        linha1.add(new JLabel("Novo nó:"));
        linha1.add(campoNovoVertice);
        linha1.add(btnAdicionarVertice);

        // Linha 2: adicionar aresta
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        comboOrigemAresta = new JComboBox<>();
        comboDestinoAresta = new JComboBox<>();
        JButton btnAdicionarAresta = new JButton("Adicionar Aresta");
        btnAdicionarAresta.addActionListener(e -> adicionarAresta());

        linha2.add(new JLabel("Ligar nó:"));
        linha2.add(comboOrigemAresta);
        linha2.add(new JLabel("com:"));
        linha2.add(comboDestinoAresta);
        linha2.add(btnAdicionarAresta);

        painel.add(linha1);
        painel.add(linha2);

        return painel;
    }

    private void adicionarVertice() {
        try {
            grafo.adicionarVertice(campoNovoVertice.getText());
            campoNovoVertice.setText("");
            atualizarCombos();
            painelGrafo.repaint();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Entrada inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void adicionarAresta() {
        try {
            String origem = (String) comboOrigemAresta.getSelectedItem();
            String destino = (String) comboDestinoAresta.getSelectedItem();
            grafo.adicionarArestaPublica(origem, destino);
            painelGrafo.repaint();
        } catch (VerticeNaoEncontradoException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Entrada inválida", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro inesperado: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===================== PAINEL CENTRAL: DESENHO DO GRAFO + RESULTADOS =====================

    private JPanel criarPainelCentral() {

        JPanel painel = new JPanel(new BorderLayout(10, 10));

        painelGrafo = new PainelGrafo();
        painelGrafo.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Visualização do Grafo",
                TitledBorder.LEFT, TitledBorder.TOP));
        painelGrafo.setPreferredSize(new Dimension(600, 400));

        JPanel painelResultados = new JPanel(new GridLayout(1, 2, 10, 0));

        areaResultadoBFS = new JTextArea();
        areaResultadoBFS.setEditable(false);
        areaResultadoBFS.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scrollBFS = new JScrollPane(areaResultadoBFS);
        scrollBFS.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Caminho - Busca em Largura (BFS)",
                TitledBorder.LEFT, TitledBorder.TOP));

        areaResultadoDFS = new JTextArea();
        areaResultadoDFS.setEditable(false);
        areaResultadoDFS.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scrollDFS = new JScrollPane(areaResultadoDFS);
        scrollDFS.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Caminho - Busca em Profundidade (DFS)",
                TitledBorder.LEFT, TitledBorder.TOP));

        painelResultados.add(scrollBFS);
        painelResultados.add(scrollDFS);
        painelResultados.setPreferredSize(new Dimension(600, 200));

        painel.add(painelGrafo, BorderLayout.CENTER);
        painel.add(painelResultados, BorderLayout.SOUTH);

        return painel;
    }

    // ===================== PAINEL INFERIOR: SELEÇÃO A/B E BUSCAS =====================

    private JPanel criarPainelBusca() {

        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        painel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Executar Buscas",
                TitledBorder.LEFT, TitledBorder.TOP));

        comboNoA = new JComboBox<>();
        comboNoB = new JComboBox<>();

        JButton btnBuscar = new JButton("Buscar Caminho (BFS e DFS)");
        btnBuscar.addActionListener(e -> executarBuscas());

        painel.add(new JLabel("Nó A (origem):"));
        painel.add(comboNoA);
        painel.add(new JLabel("Nó B (destino):"));
        painel.add(comboNoB);
        painel.add(btnBuscar);

        return painel;
    }

    private void executarBuscas() {

        limparResultados();

        String noA = (String) comboNoA.getSelectedItem();
        String noB = (String) comboNoB.getSelectedItem();

        if (grafo.getQuantidadeVertices() == 0) {
            JOptionPane.showMessageDialog(this, "O grafo está vazio. Carregue ou monte um grafo primeiro.",
                    "Grafo vazio", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (noA == null || noB == null || noA.trim().isEmpty() || noB.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione os nós A e B antes de buscar.",
                    "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> caminhoBFS;
        List<String> caminhoDFS;

        try {
            caminhoBFS = grafo.bfsCaminho(noA, noB);
            exibirCaminho(areaResultadoBFS, caminhoBFS, noA, noB);
        } catch (VerticeNaoEncontradoException ex) {
            areaResultadoBFS.setText("Erro: " + ex.getMessage());
            caminhoBFS = null;
        }

        try {
            caminhoDFS = grafo.dfsCaminho(noA, noB);
            exibirCaminho(areaResultadoDFS, caminhoDFS, noA, noB);
        } catch (VerticeNaoEncontradoException ex) {
            areaResultadoDFS.setText("Erro: " + ex.getMessage());
            caminhoDFS = null;
        }

        // Destaca no desenho o caminho do BFS (menor caminho), se existir
        painelGrafo.setCaminhoDestacado(caminhoBFS);
        painelGrafo.repaint();
    }

    private void exibirCaminho(JTextArea area, List<String> caminho, String noA, String noB) {

        if (caminho == null || caminho.isEmpty()) {
            area.setText("Não existe caminho entre \"" + noA + "\" e \"" + noB + "\".");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Passos: ").append(caminho.size()).append(" nó(s)\n\n");

        for (int i = 0; i < caminho.size(); i++) {
            sb.append(i + 1).append(". ").append(caminho.get(i));
            if (i < caminho.size() - 1) {
                sb.append("\n   |\n   v\n");
            }
        }

        area.setText(sb.toString());
        area.setCaretPosition(0);
    }

    private void limparResultados() {
        areaResultadoBFS.setText("");
        areaResultadoDFS.setText("");
        if (painelGrafo != null) {
            painelGrafo.setCaminhoDestacado(null);
        }
    }

    // ===================== ATUALIZAÇÃO DOS COMBOS =====================

    private void atualizarCombos() {

        List<String> nomes = grafo.getNomesVertices();
        String[] array = nomes.toArray(new String[0]);

        comboOrigemAresta.setModel(new DefaultComboBoxModel<>(array));
        comboDestinoAresta.setModel(new DefaultComboBoxModel<>(array));
        comboNoA.setModel(new DefaultComboBoxModel<>(array));
        comboNoB.setModel(new DefaultComboBoxModel<>(array));
    }

    // ===================== PAINEL DE DESENHO DO GRAFO =====================

    private class PainelGrafo extends JPanel {

        private List<String> caminhoDestacado;

        public void setCaminhoDestacado(List<String> caminho) {
            this.caminhoDestacado = caminho;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            List<String> nomes = grafo.getNomesVertices();
            int n = nomes.size();

            if (n == 0) {
                g2.drawString("Grafo vazio. Carregue o grafo padrão ou adicione nós.", 20, 30);
                return;
            }

            int largura = getWidth();
            int altura = getHeight();
            int raioCirculo = Math.min(largura, altura) / 2 - 80;
            int centroX = largura / 2;
            int centroY = altura / 2;

            Point[] posicoes = new Point[n];
            for (int i = 0; i < n; i++) {
                double angulo = 2 * Math.PI * i / n - Math.PI / 2;
                int x = (int) (centroX + raioCirculo * Math.cos(angulo));
                int y = (int) (centroY + raioCirculo * Math.sin(angulo));
                posicoes[i] = new Point(x, y);
            }

            // Desenha as arestas
            g2.setColor(Color.GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            for (int[] aresta : grafo.getArestas()) {
                Point p1 = posicoes[aresta[0]];
                Point p2 = posicoes[aresta[1]];
                g2.draw(new Line2D.Double(p1.x, p1.y, p2.x, p2.y));
            }

            // Destaca as arestas do caminho encontrado (BFS), se houver
            if (caminhoDestacado != null && caminhoDestacado.size() > 1) {
                g2.setColor(new Color(220, 50, 50));
                g2.setStroke(new BasicStroke(3f));
                for (int i = 0; i < caminhoDestacado.size() - 1; i++) {
                    int idxA = nomes.indexOf(caminhoDestacado.get(i));
                    int idxB = nomes.indexOf(caminhoDestacado.get(i + 1));
                    if (idxA != -1 && idxB != -1) {
                        Point p1 = posicoes[idxA];
                        Point p2 = posicoes[idxB];
                        g2.draw(new Line2D.Double(p1.x, p1.y, p2.x, p2.y));
                    }
                }
            }

            // Desenha os nós
            int diametro = 18;
            for (int i = 0; i < n; i++) {
                Point p = posicoes[i];

                boolean destacado = caminhoDestacado != null && caminhoDestacado.contains(nomes.get(i));

                g2.setColor(destacado ? new Color(220, 50, 50) : new Color(70, 120, 200));
                g2.fill(new Ellipse2D.Double(p.x - diametro / 2.0, p.y - diametro / 2.0, diametro, diametro));

                g2.setColor(Color.BLACK);
                g2.draw(new Ellipse2D.Double(p.x - diametro / 2.0, p.y - diametro / 2.0, diametro, diametro));

                FontMetrics fm = g2.getFontMetrics();
                String nome = nomes.get(i);
                int larguraTexto = fm.stringWidth(nome);

                // posiciona o texto para fora do círculo, evitando sobreposição
                int textX = p.x - larguraTexto / 2;
                int textY = (p.y < centroY) ? p.y - diametro : p.y + diametro + fm.getHeight() / 2;

                g2.drawString(nome, textX, textY);
            }
        }
    }

    // ===================== MAIN =====================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GrafoGUI gui = new GrafoGUI();
            gui.setVisible(true);
        });
    }
}
