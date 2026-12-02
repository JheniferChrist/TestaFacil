package testafacil.view.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.Timer;

/**
 * Mensagem de confirmação que aparece no canto inferior direito e some sozinha
 * (ex.: "Execução registrada. O BUG-2 foi reaberto. Ver bug").
 */
public final class Toast extends JPanel {

    private static final String CHAVE = "testafacil.toast";

    private Toast(boolean sucesso, String titulo, String mensagemHtml, String link, Runnable acao, Runnable fechar) {
        super(new BorderLayout(12, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel icone = new JLabel(new Icone(sucesso ? Icone.Tipo.CHECK : Icone.Tipo.X, 20,
                sucesso ? new Color(0x5DD47F) : new Color(0xFF8A80)));
        icone.setVerticalAlignment(JLabel.TOP);
        add(icone, BorderLayout.WEST);

        JPanel textos = new JPanel(new BorderLayout(0, 2));
        textos.setOpaque(false);
        JLabel t = Tema.rotulo(titulo, 15, true, Color.WHITE);
        textos.add(t, BorderLayout.NORTH);
        JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linha.setOpaque(false);
        if (mensagemHtml != null) {
            JLabel m = new JLabel("<html><div style='width:330px'>" + mensagemHtml + "</div></html>");
            m.setFont(Tema.fonte(14));
            m.setForeground(Color.WHITE);
            linha.add(m);
        }
        textos.add(linha, BorderLayout.CENTER);
        if (link != null && acao != null) {
            Botao b = new Botao(link, Botao.Estilo.LINK);
            b.setForeground(new Color(0xA9CBFF));
            b.addActionListener(e -> {
                fechar.run();
                acao.run();
            });
            JPanel pLink = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
            pLink.setOpaque(false);
            pLink.add(b);
            textos.add(pLink, BorderLayout.SOUTH);
        }
        add(textos, BorderLayout.CENTER);
        getAccessibleContext().setAccessibleName(titulo);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.TOAST);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
        g2.dispose();
    }

    /**
     * Mostra a mensagem por alguns segundos.
     * @param link texto do link (ex.: "Ver bug") ou null
     * @param acao o que o link faz, ou null
     */
    public static void mostrar(JRootPane raiz, boolean sucesso, String titulo, String mensagemHtml,
                               String link, Runnable acao) {
        JLayeredPane camadas = raiz.getLayeredPane();
        Object anterior = raiz.getClientProperty(CHAVE);
        if (anterior instanceof Toast) {
            camadas.remove((Toast) anterior);
        }
        Toast[] ref = new Toast[1];
        Runnable fechar = () -> {
            camadas.remove(ref[0]);
            camadas.repaint();
        };
        ref[0] = new Toast(sucesso, titulo, mensagemHtml, link, acao, fechar);
        Dimension d = ref[0].getPreferredSize();
        ref[0].setBounds(camadas.getWidth() - d.width - 24, camadas.getHeight() - d.height - 24, d.width, d.height);
        camadas.add(ref[0], JLayeredPane.POPUP_LAYER);
        raiz.putClientProperty(CHAVE, ref[0]);
        camadas.revalidate();
        camadas.repaint();
        Timer timer = new Timer(link == null ? 4500 : 7000, e -> fechar.run());
        timer.setRepeats(false);
        timer.start();
    }
}
