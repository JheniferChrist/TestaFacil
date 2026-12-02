package testafacil.view.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

/**
 * Faixa de aviso dentro da tela (informação, erro, alerta ou sucesso), com ícone e texto.
 * O texto aceita HTML simples (&lt;b&gt;) e quebra a linha na largura disponível.
 */
public class Aviso extends Cartao {

    public enum Tipo { INFO, ERRO, ALERTA, SUCESSO }

    private final JLabel icone = new JLabel();
    private final TextoQuebrado texto = new TextoQuebrado(14, false, Tema.TEXTO);

    public Aviso(Tipo tipo) {
        super(new BorderLayout(10, 0), 0);
        setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        icone.setVerticalAlignment(JLabel.TOP);
        icone.setBorder(BorderFactory.createEmptyBorder(1, 0, 0, 0));
        add(icone, BorderLayout.WEST);
        add(texto, BorderLayout.CENTER);
        setTipo(tipo);
    }

    public final void setTipo(Tipo tipo) {
        Color cor;
        Color fundo;
        Icone.Tipo i;
        switch (tipo) {
            case ERRO:
                cor = Tema.FALHOU;
                fundo = Tema.FALHOU_FUNDO;
                i = Icone.Tipo.X;
                break;
            case ALERTA:
                cor = Tema.BLOQUEADO;
                fundo = Tema.BLOQUEADO_FUNDO;
                i = Icone.Tipo.ALERTA;
                break;
            case SUCESSO:
                cor = Tema.PASSOU;
                fundo = Tema.PASSOU_FUNDO;
                i = Icone.Tipo.CHECK;
                break;
            default:
                cor = Tema.INFO;
                fundo = Tema.INFO_FUNDO;
                i = Icone.Tipo.INFO;
        }
        comCores(fundo, new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 110));
        icone.setIcon(new Icone(i, 18, cor));
        repaint();
    }

    /** Texto em HTML simples (sem a tag &lt;html&gt;). */
    public void setTexto(String html) {
        texto.setHtml(html);
        getAccessibleContext().setAccessibleName(html.replaceAll("<[^>]+>", ""));
    }
}
