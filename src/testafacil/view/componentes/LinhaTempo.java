package testafacil.view.componentes;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import testafacil.model.EventoBug;

/**
 * Histórico do bug em forma de linha do tempo (o mais recente em cima).
 */
public class LinhaTempo extends JPanel {

    public LinhaTempo() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }

    public void setEventos(List<EventoBug> eventos) {
        removeAll();
        for (int i = eventos.size() - 1; i >= 0; i--) {
            EventoBug ev = eventos.get(i);
            StringBuilder html = new StringBuilder("<b>").append(Tema.html(ev.getTitulo())).append("</b>");
            String cinza = "<font color='" + Tema.hex(Tema.TEXTO_2) + "'>";
            if (ev.getDetalhe() != null) {
                html.append(cinza).append(" · ").append(Tema.html(ev.getDetalhe())).append("</font>");
            }
            html.append(cinza).append(" · ")
                    .append(Tema.html(ev.getUsuario() == null ? "" : Formatos.primeiroNome(ev.getUsuario().getNome())))
                    .append(" · ").append(Formatos.quando(ev.getDataHora())).append("</font>");
            TextoQuebrado l = new TextoQuebrado(14, false, Tema.TEXTO);
            l.setHtml(html.toString());
            l.setBorder(BorderFactory.createEmptyBorder(5, 24, 5, 0));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(l);
        }
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getComponentCount() == 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Component primeiro = getComponent(0);
        Component ultimo = getComponent(getComponentCount() - 1);
        int y1 = primeiro.getY() + primeiro.getHeight() / 2;
        int y2 = ultimo.getY() + ultimo.getHeight() / 2;
        g2.setColor(Tema.BORDA);
        g2.fillRect(5, y1, 2, y2 - y1);
        g2.setColor(Tema.PRIMARIA);
        for (Component c : getComponents()) {
            int y = c.getY() + c.getHeight() / 2;
            g2.fillOval(1, y - 5, 10, 10);
        }
        g2.dispose();
    }
}
