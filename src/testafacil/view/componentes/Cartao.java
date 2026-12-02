package testafacil.view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Painel branco com cantos arredondados e borda cinza (os "cards" do protótipo).
 * Pode ter uma faixa colorida no topo, como os indicadores do Painel.
 */
public class Cartao extends JPanel {

    private Color faixa;
    private Color fundo = Tema.SUPERFICIE;
    private Color borda = Tema.BORDA;

    public Cartao(LayoutManager layout, int preenchimento) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(preenchimento, preenchimento, preenchimento, preenchimento));
    }

    public Cartao comFaixa(Color cor) {
        this.faixa = cor;
        return this;
    }

    /** Muda as cores (usado nos avisos coloridos). */
    public Cartao comCores(Color fundo, Color borda) {
        this.fundo = fundo;
        this.borda = borda;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape forma = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, 14, 14);
        g2.setColor(fundo);
        g2.fill(forma);
        if (faixa != null) {
            g2.setClip(forma);
            g2.setColor(faixa);
            g2.fillRect(0, 0, getWidth(), 5);
            g2.setClip(null);
        }
        g2.setColor(borda);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(forma);
        g2.dispose();
    }
}
