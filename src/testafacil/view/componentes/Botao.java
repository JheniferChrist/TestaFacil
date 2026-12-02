package testafacil.view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * Botão com o visual do guia: cantos arredondados, atalho de teclado escrito
 * ao lado do texto (ex.: "Salvar (Ctrl+S)") e contorno roxo quando recebe o foco.
 */
public class Botao extends JButton {

    public enum Estilo {
        /** Ação principal da tela (fundo azul). */
        PRIMARIO,
        /** Ação secundária (fundo branco com borda). */
        SECUNDARIO,
        /** Ação que desfaz ou inativa algo (texto vermelho). */
        PERIGO,
        /** Filtro em formato de pílula, pode ficar marcado. */
        FILTRO,
        /** Botão grande de resultado (Passou / Falhou / Bloqueado), pode ficar marcado. */
        RESULTADO,
        /** Texto sublinhado, sem caixa. */
        LINK
    }

    private static final int MARGEM_FOCO = 3;

    private final Estilo estilo;
    private final String atalho;
    private Icone icone;
    private Color destaque = Tema.PRIMARIA;
    private Color destaqueFundo = Tema.PRIMARIA_CLARA;
    private boolean marcado;

    public Botao(String texto, Estilo estilo) {
        this(texto, null, estilo);
    }

    public Botao(String texto, String atalho, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        this.atalho = atalho;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(estilo == Estilo.RESULTADO ? Tema.negrito(16)
                : estilo == Estilo.FILTRO || estilo == Estilo.LINK ? Tema.fonte(14) : Tema.negrito(14));
        setForeground(estilo == Estilo.LINK ? Tema.PRIMARIA : Tema.TEXTO);
        if (atalho != null) {
            setToolTipText(texto + " (" + atalho + ")");
        }
        getAccessibleContext().setAccessibleName(atalho == null ? texto : texto + ", atalho " + atalho);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { repaint(); }

            @Override
            public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public Botao comIcone(Icone.Tipo tipo) {
        this.icone = new Icone(tipo, estilo == Estilo.RESULTADO ? 19 : 14, Color.BLACK);
        revalidate();
        return this;
    }

    /** Cor do botão de resultado (texto, ícone e borda quando marcado). */
    public Botao comDestaque(Color cor, Color fundo) {
        this.destaque = cor;
        this.destaqueFundo = fundo;
        return this;
    }

    public boolean isMarcado() { return marcado; }

    public void setMarcado(boolean marcado) {
        this.marcado = marcado;
        getAccessibleContext().setAccessibleDescription(marcado ? "selecionado" : null);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        FontMetrics fm = getFontMetrics(fontePrincipal());
        int largura = fm.stringWidth(getText());
        if (icone != null) {
            largura += icone.getIconWidth() + (getText().isEmpty() ? 0 : 8);
        }
        if (atalho != null) {
            largura += 8 + getFontMetrics(Tema.fonte(12)).stringWidth("(" + atalho + ")");
        }
        int padH;
        int altura;
        switch (estilo) {
            case FILTRO:
                padH = 16;
                altura = 34;
                break;
            case RESULTADO:
                padH = 18;
                altura = 62;
                break;
            case LINK:
                padH = 0;
                altura = fm.getHeight() + 2;
                break;
            default:
                padH = 18;
                altura = Tema.ALTURA_CAMPO;
        }
        int m = estilo == Estilo.LINK ? 1 : MARGEM_FOCO;
        return new Dimension(largura + padH * 2 + m * 2, altura + m * 2);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    private Font fontePrincipal() {
        if (estilo == Estilo.FILTRO && marcado) {
            return Tema.negrito(14);
        }
        return getFont();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        ButtonModel m = getModel();
        boolean sobre = m.isRollover() && isEnabled();
        boolean apertado = m.isPressed() && isEnabled();

        Color fundo = null;
        Color borda = null;
        float espessura = 1.2f;
        Color texto;
        switch (estilo) {
            case PRIMARIO:
                fundo = !isEnabled() ? new Color(0xB7C4D6) : apertado || sobre ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA;
                texto = Color.WHITE;
                break;
            case PERIGO:
                fundo = sobre ? Tema.FALHOU_FUNDO : Tema.SUPERFICIE;
                borda = Tema.FALHOU;
                texto = Tema.FALHOU;
                break;
            case FILTRO:
                if (marcado) {
                    fundo = sobre ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA;
                    texto = Color.WHITE;
                } else {
                    fundo = sobre ? Tema.FUNDO : Tema.SUPERFICIE;
                    borda = Tema.BORDA_FORTE;
                    texto = Tema.TEXTO;
                }
                break;
            case RESULTADO:
                fundo = marcado ? destaqueFundo : sobre ? Tema.FUNDO : Tema.SUPERFICIE;
                borda = marcado ? destaque : Tema.BORDA_FORTE;
                espessura = marcado ? 3f : 1.4f;
                texto = destaque;
                break;
            case LINK:
                texto = getForeground();
                break;
            default: // SECUNDARIO
                fundo = !isEnabled() ? new Color(0xEDEFF2) : sobre ? Tema.FUNDO : Tema.SUPERFICIE;
                borda = Tema.BORDA_FORTE;
                texto = Tema.TEXTO;
        }
        if (!isEnabled() && estilo != Estilo.PRIMARIO) {
            texto = new Color(0x8A93A0);
            borda = borda == null ? null : Tema.BORDA;
        }

        int w = getWidth();
        int h = getHeight();
        int mg = estilo == Estilo.LINK ? 1 : MARGEM_FOCO;
        double arco = estilo == Estilo.FILTRO ? h : Tema.RAIO * 2;
        RoundRectangle2D forma = new RoundRectangle2D.Double(mg, mg, w - mg * 2 - 1, h - mg * 2 - 1, arco, arco);
        if (fundo != null) {
            g2.setColor(fundo);
            g2.fill(forma);
        }
        if (borda != null) {
            g2.setColor(borda);
            g2.setStroke(new BasicStroke(espessura));
            double d = espessura / 2;
            g2.draw(new RoundRectangle2D.Double(mg + d, mg + d, w - mg * 2 - 1 - espessura, h - mg * 2 - 1 - espessura,
                    arco, arco));
        }
        if (isFocusOwner()) {
            g2.setColor(Tema.FOCO);
            g2.setStroke(new BasicStroke(2.4f));
            g2.draw(new RoundRectangle2D.Double(1.2, 1.2, w - 3.4, h - 3.4, arco + 4, arco + 4));
        }

        // conteúdo: [ícone] texto (atalho)
        Font fTexto = fontePrincipal();
        Font fAtalho = Tema.fonte(12);
        FontMetrics fm = g2.getFontMetrics(fTexto);
        FontMetrics fma = g2.getFontMetrics(fAtalho);
        String sAtalho = atalho == null ? null : "(" + atalho + ")";
        int larguraConteudo = fm.stringWidth(getText());
        if (icone != null) {
            larguraConteudo += icone.getIconWidth() + (getText().isEmpty() ? 0 : 8);
        }
        if (sAtalho != null) {
            larguraConteudo += 8 + fma.stringWidth(sAtalho);
        }
        int x = estilo == Estilo.LINK ? 1 : (w - larguraConteudo) / 2;
        int base = (h - fm.getHeight()) / 2 + fm.getAscent();
        if (icone != null) {
            icone.setCor(texto);
            icone.paintIcon(this, g2, x, (h - icone.getIconHeight()) / 2);
            x += icone.getIconWidth() + (getText().isEmpty() ? 0 : 8);
        }
        g2.setColor(texto);
        g2.setFont(fTexto);
        g2.drawString(getText(), x, base);
        if (estilo == Estilo.LINK) {
            g2.drawLine(x, base + 2, x + fm.stringWidth(getText()), base + 2);
        }
        x += fm.stringWidth(getText());
        if (sAtalho != null) {
            g2.setFont(fAtalho);
            g2.setColor(new Color(texto.getRed(), texto.getGreen(), texto.getBlue(), 215));
            g2.drawString(sAtalho, x + 8, base);
        }
        g2.dispose();
    }
}
