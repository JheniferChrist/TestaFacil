package testafacil.view.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

/**
 * FlowLayout que passa os componentes para a linha de baixo quando não cabem
 * (o FlowLayout padrão simplesmente esconde o que sobra). Usado nos filtros em pílula.
 */
public class FluxoQuebrado extends FlowLayout {

    public FluxoQuebrado(int hgap, int vgap) {
        super(FlowLayout.LEFT, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container alvo) {
        return calcular(alvo, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container alvo) {
        Dimension d = calcular(alvo, false);
        d.width -= getHgap() + 1;
        return d;
    }

    private Dimension calcular(Container alvo, boolean preferido) {
        synchronized (alvo.getTreeLock()) {
            Container pai = alvo.getParent();
            int largura = pai != null && pai.getWidth() > 0 ? pai.getWidth() : Integer.MAX_VALUE;
            Insets in = alvo.getInsets();
            int maxLargura = largura - in.left - in.right - getHgap() * 2;
            Dimension total = new Dimension(0, 0);
            int linhaLargura = 0;
            int linhaAltura = 0;
            for (Component c : alvo.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                Dimension d = preferido ? c.getPreferredSize() : c.getMinimumSize();
                if (linhaLargura + d.width > maxLargura && linhaLargura > 0) {
                    total.width = Math.max(total.width, linhaLargura);
                    total.height += linhaAltura + getVgap();
                    linhaLargura = 0;
                    linhaAltura = 0;
                }
                linhaLargura += d.width + getHgap();
                linhaAltura = Math.max(linhaAltura, d.height);
            }
            total.width = Math.max(total.width, linhaLargura);
            total.height += linhaAltura;
            total.width += in.left + in.right + getHgap() * 2;
            total.height += in.top + in.bottom;
            return total;
        }
    }
}
