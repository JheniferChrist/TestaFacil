package testafacil.view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.text.JTextComponent;

/**
 * Fábrica dos campos de formulário com o visual do guia:
 * borda cinza, borda roxa grossa no foco e borda vermelha quando há erro.
 */
public final class Campos {

    private static final String ERRO = "testafacil.erro";

    private Campos() {
    }

    // ---------- campos ----------

    public static CampoTexto texto(String dica) {
        CampoTexto c = new CampoTexto(dica);
        prepararTexto(c);
        return c;
    }

    public static CampoSenha senha() {
        CampoSenha c = new CampoSenha();
        prepararTexto(c);
        return c;
    }

    private static void prepararTexto(JTextField c) {
        c.setFont(Tema.fonte(15));
        c.setForeground(Tema.TEXTO);
        c.setOpaque(false);
        c.setBorder(new BordaCampo(c, false));
        c.setPreferredSize(new Dimension(120, Tema.ALTURA_CAMPO + 4));
        c.setMinimumSize(new Dimension(80, Tema.ALTURA_CAMPO + 4));
        repintarNoFoco(c, c);
    }

    /** Área de texto de várias linhas; use rolagem() para colocar na tela. */
    public static JTextArea area() {
        JTextArea a = new JTextArea();
        a.setFont(Tema.fonte(15));
        a.setForeground(Tema.TEXTO);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 6, 4, 6));
        // Tab sai do campo (em vez de inserir tabulação), como nos outros campos.
        a.setFocusTraversalKeys(java.awt.KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        a.setFocusTraversalKeys(java.awt.KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        a.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), "nada");
        return a;
    }

    public static JScrollPane rolagem(JTextArea area, int linhas) {
        JScrollPane s = new JScrollPane(area, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.setOpaque(false);
        s.getViewport().setBackground(Tema.SUPERFICIE);
        s.setBorder(new BordaCampo(area, true));
        int altura = area.getFontMetrics(area.getFont()).getHeight() * linhas + 22;
        s.setPreferredSize(new Dimension(120, altura));
        s.setMinimumSize(new Dimension(80, altura));
        repintarNoFoco(area, s);
        return s;
    }

    public static <T> JComboBox<T> combo(List<T> itens) {
        JComboBox<T> c = new JComboBox<>();
        for (T item : itens) {
            c.addItem(item);
        }
        c.setFont(Tema.fonte(15));
        c.setBackground(Tema.SUPERFICIE);
        c.setPreferredSize(new Dimension(Math.max(140, c.getPreferredSize().width + 16), Tema.ALTURA_CAMPO + 4));
        c.setMinimumSize(new Dimension(100, Tema.ALTURA_CAMPO + 4));
        return c;
    }

    private static void repintarNoFoco(Component origem, JComponent alvo) {
        origem.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                alvo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                alvo.repaint();
            }
        });
    }

    // ---------- rótulos e mensagens ----------

    /** Rótulo do campo; obrigatório ganha um asterisco vermelho. */
    public static JLabel rotulo(String texto, boolean obrigatorio) {
        String html = "<html>" + Tema.html(texto)
                + (obrigatorio ? " <font color='" + Tema.hex(Tema.FALHOU) + "'>*</font>" : "") + "</html>";
        JLabel l = new JLabel(html);
        l.setFont(Tema.negrito(14));
        l.setForeground(Tema.TEXTO);
        l.getAccessibleContext().setAccessibleName(texto + (obrigatorio ? ", obrigatório" : ""));
        return l;
    }

    /** Liga o rótulo ao campo: leitores de tela e o atalho Alt+letra encontram o campo. */
    public static JLabel rotulo(String texto, boolean obrigatorio, JComponent campo) {
        JLabel l = rotulo(texto, obrigatorio);
        l.setLabelFor(campo instanceof JScrollPane ? ((JScrollPane) campo).getViewport().getView() : campo);
        return l;
    }

    /** Mensagem de erro que fica embaixo do campo (invisível até ter erro). */
    public static JLabel mensagemErro() {
        // Largura preferida limitada: uma mensagem longa não empurra o formulário para fora da tela.
        JLabel l = new JLabel(" ") {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                return new Dimension(Math.min(d.width, 160), d.height);
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }
        };
        l.setFont(Tema.fonte(13));
        l.setForeground(Tema.FALHOU);
        l.setIcon(new Icone(Icone.Tipo.X, 13, Tema.FALHOU));
        l.setIconTextGap(6);
        l.setVisible(false);
        return l;
    }

    /** Marca o campo com erro (mensagem != null) ou limpa o erro (mensagem == null). */
    public static void erro(JComponent campo, JLabel rotuloErro, String mensagem) {
        campo.putClientProperty(ERRO, mensagem != null);
        campo.repaint();
        if (rotuloErro != null) {
            rotuloErro.setText(mensagem == null ? " " : mensagem);
            rotuloErro.setVisible(mensagem != null);
        }
    }

    static boolean temErro(Component c) {
        return c instanceof JComponent && Boolean.TRUE.equals(((JComponent) c).getClientProperty(ERRO));
    }

    // ---------- classes dos campos ----------

    /** Campo de texto com dica cinza quando vazio (placeholder) e fundo arredondado. */
    public static class CampoTexto extends JTextField {

        private final String dica;

        public CampoTexto(String dica) {
            this.dica = dica;
            if (dica != null) {
                getAccessibleContext().setAccessibleDescription(dica);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            pintarFundo(this, g);
            super.paintComponent(g);
            if (dica != null && getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x6B7480));
                g2.setFont(getFont());
                Insets in = getInsets();
                int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
                g2.drawString(dica, in.left, y);
                g2.dispose();
            }
        }
    }

    /** Campo de senha com o mesmo visual do CampoTexto. */
    public static class CampoSenha extends JPasswordField {

        @Override
        protected void paintComponent(Graphics g) {
            pintarFundo(this, g);
            super.paintComponent(g);
        }
    }

    private static void pintarFundo(JTextComponent c, Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isEnabled() && c.isEditable() ? Tema.SUPERFICIE : Tema.SOMENTE_LEITURA);
        g2.fill(new RoundRectangle2D.Double(1, 1, c.getWidth() - 2, c.getHeight() - 2, 10, 10));
        g2.dispose();
    }

    /**
     * Borda arredondada: cinza (normal), roxa de 2,5px (foco) ou vermelha de 2px (erro).
     * O foco bem visível ajuda quem navega só pelo teclado.
     */
    static class BordaCampo extends AbstractBorder {

        private final JComponent alvoFoco;
        private final boolean pintarFundo;

        BordaCampo(JComponent alvoFoco, boolean pintarFundo) {
            this.alvoFoco = alvoFoco;
            this.pintarFundo = pintarFundo;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean erro = temErro(c);
            boolean foco = alvoFoco.isFocusOwner();
            boolean editavel = alvoFoco.isEnabled()
                    && (!(alvoFoco instanceof JTextComponent) || ((JTextComponent) alvoFoco).isEditable());
            if (pintarFundo) {
                g2.setColor(editavel ? Tema.SUPERFICIE : Tema.SOMENTE_LEITURA);
                g2.fill(new RoundRectangle2D.Double(x + 1, y + 1, w - 2, h - 2, 10, 10));
            }
            float esp = foco ? 2.5f : erro ? 2f : 1.2f;
            g2.setColor(foco ? Tema.FOCO : erro ? Tema.FALHOU : editavel ? Tema.BORDA_FORTE : Tema.BORDA);
            g2.setStroke(new BasicStroke(esp));
            double d = esp / 2 + .5;
            g2.draw(new RoundRectangle2D.Double(x + d, y + d, w - 2 * d, h - 2 * d, 10, 10));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return pintarFundo ? new Insets(6, 8, 6, 4) : new Insets(4, 12, 4, 12);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            Insets i = getBorderInsets(c);
            insets.set(i.top, i.left, i.bottom, i.right);
            return insets;
        }
    }
}
