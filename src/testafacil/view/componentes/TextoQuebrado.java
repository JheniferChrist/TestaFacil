package testafacil.view.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JEditorPane;
import javax.swing.SwingUtilities;

/**
 * Texto (com HTML simples: &lt;b&gt;, &lt;br&gt;, cores) que quebra a linha na largura
 * disponível. Diferente do JLabel com HTML, se adapta quando a janela muda de tamanho.
 */
public class TextoQuebrado extends JEditorPane {

    private int alturaAnterior = -1;

    public TextoQuebrado(int tamanho, boolean negrito, Color cor) {
        super("text/html", "");
        setEditable(false);
        setOpaque(false);
        setFocusable(false);
        setBorder(null);
        putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        setFont(negrito ? Tema.negrito(tamanho) : Tema.fonte(tamanho));
        setForeground(cor);
        // Sem isso, trocar o texto rola a tela até o cursor (fim do texto).
        ((javax.swing.text.DefaultCaret) getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        // Ao mudar a largura, a altura necessária muda: pede um novo layout.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int altura = TextoQuebrado.super.getPreferredSize().height;
                if (altura != alturaAnterior) {
                    alturaAnterior = altura;
                    SwingUtilities.invokeLater(() -> {
                        revalidate();
                        repaint();
                    });
                }
            }
        });
    }

    /** Conteúdo em HTML simples (sem as tags html/body). */
    public void setHtml(String html) {
        setText("<html><body>" + (html == null ? "" : html) + "</body></html>");
        getAccessibleContext().setAccessibleName(html == null ? "" : html.replaceAll("<[^>]+>", " "));
        revalidate();
    }

    /** Texto puro (escapa &lt; &gt; &amp; e mantém as quebras de linha). */
    public void setTexto(String texto) {
        setHtml(Tema.html(texto));
    }

    /**
     * Largura preferida pequena para nunca empurrar o layout para fora da tela;
     * o gerenciador de layout estica o componente até a largura disponível.
     */
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.min(d.width, 80), d.height);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(40, getPreferredSize().height);
    }
}
