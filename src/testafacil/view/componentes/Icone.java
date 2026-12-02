package testafacil.view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Ícones desenhados com Java2D, sem depender de imagens nem de fontes de símbolos.
 * Cada estado também tem ícone e texto, nunca só cor (acessibilidade para daltonismo).
 */
public class Icone implements Icon {

    public enum Tipo {
        CHECK, X, ALERTA, CIRCULO, MEIO_CIRCULO, SETA_CIMA, QUADRADO, SETA_BAIXO, LOSANGO,
        GRADE, LISTA, PLAY, ASTERISCO, DOCUMENTO, PESSOA, INFO, ATUALIZAR, MAIS, SAIR
    }

    private final Tipo tipo;
    private final int tamanho;
    private Color cor;

    public Icone(Tipo tipo, int tamanho, Color cor) {
        this.tipo = tipo;
        this.tamanho = tamanho;
        this.cor = cor;
    }

    public Tipo getTipo() { return tipo; }

    public void setCor(Color cor) { this.cor = cor; }

    @Override
    public int getIconWidth() { return tamanho; }

    @Override
    public int getIconHeight() { return tamanho; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(cor);
        double s = tamanho;
        float traco = (float) Math.max(1.6, s / 8.5);
        g2.setStroke(new BasicStroke(traco, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case CHECK: {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .16, s * .54);
                p.lineTo(s * .40, s * .78);
                p.lineTo(s * .86, s * .22);
                g2.draw(p);
                break;
            }
            case X:
                g2.draw(new Line2D.Double(s * .22, s * .22, s * .78, s * .78));
                g2.draw(new Line2D.Double(s * .78, s * .22, s * .22, s * .78));
                break;
            case ALERTA: {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .5, s * .1);
                p.lineTo(s * .94, s * .88);
                p.lineTo(s * .06, s * .88);
                p.closePath();
                g2.setStroke(new BasicStroke(traco * .85f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(p);
                g2.draw(new Line2D.Double(s * .5, s * .38, s * .5, s * .6));
                g2.fill(new Ellipse2D.Double(s * .5 - traco * .6, s * .72, traco * 1.2, traco * 1.2));
                break;
            }
            case CIRCULO:
                g2.draw(new Ellipse2D.Double(s * .14, s * .14, s * .72, s * .72));
                break;
            case MEIO_CIRCULO:
                g2.draw(new Ellipse2D.Double(s * .14, s * .14, s * .72, s * .72));
                g2.fill(new Arc2D.Double(s * .14, s * .14, s * .72, s * .72, 90, 180, Arc2D.PIE));
                break;
            case SETA_CIMA: {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .5, s * .14);
                p.lineTo(s * .9, s * .84);
                p.lineTo(s * .1, s * .84);
                p.closePath();
                g2.fill(p);
                break;
            }
            case SETA_BAIXO: {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .1, s * .16);
                p.lineTo(s * .9, s * .16);
                p.lineTo(s * .5, s * .86);
                p.closePath();
                g2.fill(p);
                break;
            }
            case QUADRADO:
                g2.fill(new Rectangle2D.Double(s * .18, s * .18, s * .64, s * .64));
                break;
            case LOSANGO: {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .5, s * .12);
                p.lineTo(s * .86, s * .5);
                p.lineTo(s * .5, s * .88);
                p.lineTo(s * .14, s * .5);
                p.closePath();
                g2.fill(p);
                break;
            }
            case GRADE: {
                double q = s * .22;
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        g2.fill(new Rectangle2D.Double(s * .1 + i * (q + s * .07), s * .1 + j * (q + s * .07), q, q));
                    }
                }
                break;
            }
            case LISTA:
                for (int i = 0; i < 3; i++) {
                    double yy = s * (.24 + i * .26);
                    g2.draw(new Line2D.Double(s * .12, yy, s * .88, yy));
                }
                break;
            case PLAY: {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .2, s * .1);
                p.lineTo(s * .88, s * .5);
                p.lineTo(s * .2, s * .9);
                p.closePath();
                g2.fill(p);
                break;
            }
            case ASTERISCO:
                g2.setStroke(new BasicStroke(traco * 1.25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 3; i++) {
                    double a = Math.toRadians(90 + i * 60);
                    double dx = Math.cos(a) * s * .38;
                    double dy = Math.sin(a) * s * .38;
                    g2.draw(new Line2D.Double(s * .5 - dx, s * .5 - dy, s * .5 + dx, s * .5 + dy));
                }
                break;
            case DOCUMENTO:
                g2.draw(new RoundRectangle2D.Double(s * .14, s * .12, s * .72, s * .76, s * .12, s * .12));
                g2.draw(new Line2D.Double(s * .3, s * .38, s * .7, s * .38));
                g2.draw(new Line2D.Double(s * .3, s * .62, s * .7, s * .62));
                break;
            case PESSOA:
                g2.draw(new Ellipse2D.Double(s * .32, s * .1, s * .36, s * .36));
                g2.draw(new Arc2D.Double(s * .14, s * .56, s * .72, s * .7, 0, 180, Arc2D.OPEN));
                break;
            case INFO:
                g2.setStroke(new BasicStroke(traco * .8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(s * .08, s * .08, s * .84, s * .84));
                g2.draw(new Line2D.Double(s * .5, s * .46, s * .5, s * .72));
                g2.fill(new Ellipse2D.Double(s * .5 - traco * .6, s * .26, traco * 1.2, traco * 1.2));
                break;
            case ATUALIZAR: {
                g2.draw(new Arc2D.Double(s * .16, s * .16, s * .68, s * .68, 70, 290, Arc2D.OPEN));
                Path2D p = new Path2D.Double();
                p.moveTo(s * .56, s * .04);
                p.lineTo(s * .74, s * .2);
                p.lineTo(s * .54, s * .32);
                g2.draw(p);
                break;
            }
            case MAIS:
                g2.draw(new Line2D.Double(s * .5, s * .18, s * .5, s * .82));
                g2.draw(new Line2D.Double(s * .18, s * .5, s * .82, s * .5));
                break;
            case SAIR: {
                g2.draw(new Line2D.Double(s * .36, s * .5, s * .9, s * .5));
                Path2D p = new Path2D.Double();
                p.moveTo(s * .72, s * .32);
                p.lineTo(s * .9, s * .5);
                p.lineTo(s * .72, s * .68);
                g2.draw(p);
                Path2D porta = new Path2D.Double();
                porta.moveTo(s * .56, s * .16);
                porta.lineTo(s * .12, s * .16);
                porta.lineTo(s * .12, s * .84);
                porta.lineTo(s * .56, s * .84);
                g2.draw(porta);
                break;
            }
            default:
                break;
        }
        g2.dispose();
    }
}
