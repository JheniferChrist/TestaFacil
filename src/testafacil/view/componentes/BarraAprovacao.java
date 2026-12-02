package testafacil.view.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * Barra horizontal empilhada do Painel: passou / falhou / bloqueado / não executado.
 * Cada parte tem o número escrito dentro (quando cabe), não só a cor.
 */
public class BarraAprovacao extends JPanel {

    private static final Color[] CORES = {Tema.PASSOU, Tema.FALHOU, Tema.BLOQUEADO, Tema.NEUTRO};
    private static final String[] NOMES = {"passou", "falhou", "bloq.", "não exec."};

    private int[] valores = {0, 0, 0, 0};

    public BarraAprovacao() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 32));
        setFont(Tema.negrito(13));
    }

    public void setValores(int passou, int falhou, int bloqueado, int naoExecutado) {
        valores = new int[]{passou, falhou, bloqueado, naoExecutado};
        getAccessibleContext().setAccessibleName(passou + " passou, " + falhou + " falhou, "
                + bloqueado + " bloqueado, " + naoExecutado + " não executado");
        setToolTipText(getAccessibleContext().getAccessibleName());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int total = 0;
        for (int v : valores) {
            total += v;
        }
        Shape forma = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.setColor(Tema.NEUTRO_FUNDO);
        g2.fill(forma);
        if (total > 0) {
            g2.setClip(forma);
            FontMetrics fm = g2.getFontMetrics(getFont());
            g2.setFont(getFont());
            double x = 0;
            for (int i = 0; i < valores.length; i++) {
                if (valores[i] == 0) {
                    continue;
                }
                double w = (getWidth() - 1) * (double) valores[i] / total;
                g2.setColor(CORES[i]);
                g2.fill(new java.awt.geom.Rectangle2D.Double(x, 0, w + 1, getHeight()));
                String rotulo = valores[i] + " " + NOMES[i];
                if (fm.stringWidth(rotulo) + 12 > w) {
                    rotulo = String.valueOf(valores[i]);
                }
                if (fm.stringWidth(rotulo) + 6 <= w) {
                    g2.setColor(Color.WHITE);
                    g2.drawString(rotulo, (float) (x + (w - fm.stringWidth(rotulo)) / 2),
                            (getHeight() - fm.getHeight()) / 2f + fm.getAscent());
                }
                x += w;
            }
            g2.setClip(null);
        }
        g2.dispose();
    }
}
