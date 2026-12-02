package testafacil.view.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import testafacil.model.Prioridade;
import testafacil.model.ResultadoExecucao;
import testafacil.model.StatusBug;

/**
 * Etiqueta colorida de estado (ex.: "✓ Passou", "✕ Falhou", "◆ Resolvido").
 * Sempre tem ícone + texto, para não depender só da cor.
 */
public class Chip extends JPanel {

    private String texto;
    private Icone icone;
    private Color cor;
    private Color fundo;
    private boolean semFundo;

    public Chip() {
        setOpaque(false);
        setFont(Tema.fonte(14));
    }

    public Chip definir(String texto, Icone.Tipo tipo, Color cor, Color fundo) {
        this.texto = texto;
        this.icone = new Icone(tipo, 14, cor);
        this.cor = cor;
        this.fundo = fundo;
        this.semFundo = fundo == null;
        getAccessibleContext().setAccessibleName(texto);
        revalidate();
        repaint();
        return this;
    }

    /** Resultado da execução; null = "Não executado". */
    public Chip resultado(ResultadoExecucao r) {
        if (r == null) {
            return definir("Não executado", Icone.Tipo.CIRCULO, Tema.NEUTRO, Tema.NEUTRO_FUNDO);
        }
        switch (r) {
            case PASSOU:
                return definir("Passou", Icone.Tipo.CHECK, Tema.PASSOU, Tema.PASSOU_FUNDO);
            case FALHOU:
                return definir("Falhou", Icone.Tipo.X, Tema.FALHOU, Tema.FALHOU_FUNDO);
            default:
                return definir("Bloqueado", Icone.Tipo.ALERTA, Tema.BLOQUEADO, Tema.BLOQUEADO_FUNDO);
        }
    }

    public Chip status(StatusBug s) {
        switch (s) {
            case ABERTO:
                return definir("Aberto", Icone.Tipo.X, Tema.FALHOU, Tema.FALHOU_FUNDO);
            case EM_CORRECAO:
                return definir("Em Correção", Icone.Tipo.MEIO_CIRCULO, Tema.BLOQUEADO, Tema.BLOQUEADO_FUNDO);
            case RESOLVIDO:
                return definir("Resolvido", Icone.Tipo.LOSANGO, Tema.INFO, Tema.INFO_FUNDO);
            default:
                return definir("Fechado", Icone.Tipo.CHECK, Tema.PASSOU, Tema.PASSOU_FUNDO);
        }
    }

    public Chip situacao(boolean ativo) {
        return ativo ? definir("Ativo", Icone.Tipo.CHECK, Tema.PASSOU, Tema.PASSOU_FUNDO)
                : definir("Inativo", Icone.Tipo.CIRCULO, Tema.NEUTRO, Tema.NEUTRO_FUNDO);
    }

    /** Prioridade aparece sem fundo: ▲ Alta, ■ Média, ▼ Baixa. */
    public Chip prioridade(Prioridade p) {
        switch (p) {
            case ALTA:
                return definir("Alta", Icone.Tipo.SETA_CIMA, Tema.FALHOU, null);
            case MEDIA:
                return definir("Média", Icone.Tipo.QUADRADO, Tema.BLOQUEADO, null);
            default:
                return definir("Baixa", Icone.Tipo.SETA_BAIXO, Tema.NEUTRO, null);
        }
    }

    public static Color corDaPrioridade(Prioridade p) {
        return p == Prioridade.ALTA ? Tema.FALHOU : p == Prioridade.MEDIA ? Tema.BLOQUEADO : Tema.NEUTRO;
    }

    @Override
    public Dimension getPreferredSize() {
        if (texto == null) {
            return new Dimension(0, 0);
        }
        FontMetrics fm = getFontMetrics(getFont());
        int pad = semFundo ? 0 : 12;
        return new Dimension(pad * 2 + 14 + 6 + fm.stringWidth(texto), fm.getHeight() + 10);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (texto == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Dimension d = getPreferredSize();
        int y0 = (getHeight() - d.height) / 2;
        if (!semFundo) {
            g2.setColor(fundo);
            g2.fill(new RoundRectangle2D.Double(0, y0, d.width, d.height, d.height, d.height));
        }
        int x = semFundo ? 0 : 12;
        icone.paintIcon(this, g2, x, (getHeight() - 14) / 2);
        g2.setColor(cor);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, x + 20, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
