package testafacil.view.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import testafacil.model.Prioridade;
import testafacil.model.ResultadoExecucao;
import testafacil.model.StatusBug;

/**
 * Deixa as JTable com o visual do guia e trata os valores especiais
 * (resultado, status, prioridade e situação aparecem como etiquetas coloridas).
 */
public final class Tabelas {

    /** Valor usado na coluna "Última execução" quando o caso nunca foi executado. */
    public static final Object NAO_EXECUTADO = new Object();

    private static final String APAGADA = "testafacil.linhaApagada";

    private Tabelas() {
    }

    /** Valor de uma coluna de ação: aparece como um botão dentro da célula. */
    public static final class Acao {

        final String texto;
        final Icone.Tipo icone;

        public Acao(String texto, Icone.Tipo icone) {
            this.texto = texto;
            this.icone = icone;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    public static JTable criar(ModeloTabela<?> modelo) {
        JTable t = new JTable(modelo);
        t.setRowHeight(Tema.ALTURA_LINHA + 4);
        t.setFont(Tema.fonte(15));
        t.setForeground(Tema.TEXTO);
        t.setBackground(Tema.SUPERFICIE);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xE3E7ED));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new RendererCabecalho());
        t.getTableHeader().setPreferredSize(new Dimension(10, 42));
        t.getTableHeader().setBackground(Tema.CABECALHO_TABELA);
        Renderer r = new Renderer();
        t.setDefaultRenderer(Object.class, r);
        t.setDefaultRenderer(Boolean.class, r);
        // Tab sai da tabela (em vez de andar de célula em célula), para navegar pelo teclado.
        t.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        t.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        return t;
    }

    /** Larguras preferidas das colunas, na ordem. */
    public static void larguras(JTable t, int... larguras) {
        for (int i = 0; i < larguras.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
    }

    /** Linhas para mostrar em cinza (ex.: casos inativos). Recebe o índice da linha no modelo. */
    public static void linhasApagadas(JTable t, IntPredicate apagada) {
        t.putClientProperty(APAGADA, apagada);
    }

    /** Duplo clique ou Enter na linha chamam a ação com o índice da linha no modelo. */
    public static void aoAbrir(JTable t, IntConsumer acao) {
        t.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "abrirLinha");
        t.getActionMap().put("abrirLinha", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (t.getSelectedRow() >= 0) {
                    acao.accept(t.convertRowIndexToModel(t.getSelectedRow()));
                }
            }
        });
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = t.rowAtPoint(e.getPoint());
                int coluna = t.columnAtPoint(e.getPoint());
                boolean naAcao = linha >= 0 && coluna >= 0 && t.getValueAt(linha, coluna) instanceof Acao;
                if (e.getClickCount() == 2 && linha >= 0 && !naAcao) {
                    acao.accept(t.convertRowIndexToModel(linha));
                }
            }
        });
    }

    /** Clique no botão de uma coluna de ação chama a ação com o índice da linha no modelo. */
    public static void aoClicarAcao(JTable t, IntConsumer acao) {
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = t.rowAtPoint(e.getPoint());
                int coluna = t.columnAtPoint(e.getPoint());
                if (linha >= 0 && coluna >= 0 && t.getValueAt(linha, coluna) instanceof Acao) {
                    acao.accept(t.convertRowIndexToModel(linha));
                }
            }
        });
    }

    /**
     * Coloca a tabela dentro de um cartão com rodapé (contagem à esquerda, dica à direita).
     */
    public static Cartao emCartao(JTable t, JComponent rodapeEsquerda, JComponent rodapeDireita) {
        Cartao c = new Cartao(new BorderLayout(), 1);
        JScrollPane s = new JScrollPane(t);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.getViewport().setBackground(Tema.SUPERFICIE);
        s.setOpaque(false);
        c.add(s, BorderLayout.CENTER);
        if (rodapeEsquerda != null || rodapeDireita != null) {
            JPanel rodape = new JPanel(new BorderLayout());
            rodape.setBackground(Tema.CABECALHO_TABELA);
            rodape.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                    BorderFactory.createEmptyBorder(10, 16, 10, 16)));
            if (rodapeEsquerda != null) {
                rodape.add(rodapeEsquerda, BorderLayout.WEST);
            }
            if (rodapeDireita != null) {
                rodape.add(rodapeDireita, BorderLayout.EAST);
            }
            c.add(rodape, BorderLayout.SOUTH);
        }
        return c;
    }

    // ---------- renderizadores ----------

    private static class RendererCabecalho extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
            l.setText(value == null ? "" : value.toString().toUpperCase());
            l.setFont(Tema.negrito(13));
            l.setForeground(Tema.TEXTO_2);
            l.setBackground(Tema.CABECALHO_TABELA);
            l.setOpaque(true);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                    BorderFactory.createEmptyBorder(0, 16, 0, 8)));
            return l;
        }
    }

    /** Desenha cada célula: texto, etiqueta colorida ou botão de ação. */
    private static class Renderer extends JPanel implements TableCellRenderer {

        private final JLabel texto = new JLabel();
        private final Chip chip = new Chip();
        private boolean barra;

        Renderer() {
            super(new FlowLayout(FlowLayout.LEFT, 0, 0));
            setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 8));
            texto.setFont(Tema.fonte(15));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object v, boolean selecionada,
                                                       boolean foco, int linha, int coluna) {
            removeAll();
            setBackground(selecionada ? Tema.PRIMARIA_CLARA : Tema.SUPERFICIE);
            barra = selecionada && coluna == 0;
            IntPredicate apagada = (IntPredicate) table.getClientProperty(APAGADA);
            boolean cinza = apagada != null && apagada.test(table.convertRowIndexToModel(linha));
            int alturaUtil = table.getRowHeight(linha);
            Component conteudo;
            if (v == NAO_EXECUTADO || v instanceof ResultadoExecucao) {
                conteudo = chip.resultado(v == NAO_EXECUTADO ? null : (ResultadoExecucao) v);
            } else if (v instanceof StatusBug) {
                conteudo = chip.status((StatusBug) v);
            } else if (v instanceof Prioridade) {
                conteudo = chip.prioridade((Prioridade) v);
            } else if (v instanceof Boolean) {
                conteudo = chip.situacao((Boolean) v);
            } else if (v instanceof Acao) {
                Acao a = (Acao) v;
                Botao b = new Botao(a.texto, Botao.Estilo.SECUNDARIO);
                if (a.icone != null) {
                    b.comIcone(a.icone);
                }
                b.setPreferredSize(new Dimension(b.getPreferredSize().width, 36));
                conteudo = b;
            } else {
                texto.setText(v == null ? "" : v.toString());
                texto.setForeground(cinza ? Tema.NEUTRO : Tema.TEXTO);
                texto.setFont(Tema.fonte(15));
                conteudo = texto;
            }
            Dimension d = conteudo.getPreferredSize();
            ((FlowLayout) getLayout()).setVgap(Math.max(0, (alturaUtil - d.height) / 2));
            add(conteudo);
            if (v != null && !(v instanceof Acao)) {
                getAccessibleContext().setAccessibleName(v == NAO_EXECUTADO ? "Não executado" : v.toString());
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (barra) {
                g.setColor(Tema.PRIMARIA);
                g.fillRect(0, 0, 4, getHeight());
            }
        }
    }
}
