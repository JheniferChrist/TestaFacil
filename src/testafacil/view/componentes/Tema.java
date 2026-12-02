package testafacil.view.componentes;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import javax.swing.JLabel;
import javax.swing.UIManager;

/**
 * Cores, fontes e medidas do guia visual da Etapa 2 (mesmos tokens do estilo.css).
 * Todas as telas usam estas constantes, assim o visual fica consistente
 * e uma mudança de cor é feita em um lugar só.
 */
public final class Tema {

    // Cores principais
    public static final Color PRIMARIA = new Color(0x1E4E8C);
    public static final Color PRIMARIA_ESCURA = new Color(0x143766);
    public static final Color PRIMARIA_CLARA = new Color(0xE8EFF8);
    public static final Color FUNDO = new Color(0xF3F5F8);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color BORDA = new Color(0xC5CDD8);
    public static final Color BORDA_FORTE = new Color(0x7B8696);
    public static final Color TEXTO = new Color(0x1B2430);
    public static final Color TEXTO_2 = new Color(0x4B5563);
    public static final Color FOCO = new Color(0x7A3EB1);
    public static final Color CABECALHO_TABELA = new Color(0xF7F8FA);
    public static final Color SOMENTE_LEITURA = new Color(0xF1F3F6);

    // Cores de estado (texto/ícone + fundo claro) - contraste mínimo 4.5:1 (WCAG AA)
    public static final Color PASSOU = new Color(0x1B7A35);
    public static final Color PASSOU_FUNDO = new Color(0xE5F4E9);
    public static final Color FALHOU = new Color(0xB42318);
    public static final Color FALHOU_FUNDO = new Color(0xFDECEA);
    public static final Color BLOQUEADO = new Color(0x8A5300);
    public static final Color BLOQUEADO_FUNDO = new Color(0xFFF4DB);
    public static final Color NEUTRO = new Color(0x5B6675);
    public static final Color NEUTRO_FUNDO = new Color(0xEEF0F3);
    public static final Color INFO = PRIMARIA;
    public static final Color INFO_FUNDO = PRIMARIA_CLARA;
    public static final Color TOAST = new Color(0x1B2430);

    // Medidas
    public static final int RAIO = 8;
    public static final int ALTURA_CAMPO = 38;
    public static final int ALTURA_LINHA = 40;

    private static final String FAMILIA = escolherFamilia();

    private Tema() {
    }

    /** Segoe UI (padrão do Windows); se não existir, a fonte sem serifa do Java. */
    private static String escolherFamilia() {
        String[] disponiveis = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        return Arrays.asList(disponiveis).contains("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;
    }

    public static Font fonte(int tamanho) {
        return new Font(FAMILIA, Font.PLAIN, tamanho);
    }

    public static Font negrito(int tamanho) {
        return new Font(FAMILIA, Font.BOLD, tamanho);
    }

    /** Aplica a fonte do tema como padrão dos componentes Swing. */
    public static void aplicarPadroes() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Sem o visual do sistema operacional, o Swing usa o visual padrão (Metal).
        }
        Font base = fonte(14);
        for (String chave : new String[]{"Label.font", "Button.font", "TextField.font", "PasswordField.font",
            "TextArea.font", "ComboBox.font", "CheckBox.font", "RadioButton.font", "Table.font",
            "TableHeader.font", "List.font", "OptionPane.messageFont", "OptionPane.buttonFont", "ToolTip.font"}) {
            UIManager.put(chave, base);
        }
        UIManager.put("ToolTip.background", TOAST);
        UIManager.put("ToolTip.foreground", Color.WHITE);
    }

    /** Ícone da janela: quadrado azul com a letra T (desenhado, sem arquivo de imagem). */
    public static java.awt.Image iconeApp() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(64, 64,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = img.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(PRIMARIA);
        g.fillRoundRect(0, 0, 64, 64, 16, 16);
        g.setColor(Color.WHITE);
        g.setFont(negrito(42));
        java.awt.FontMetrics fm = g.getFontMetrics();
        g.drawString("T", (64 - fm.stringWidth("T")) / 2, (64 - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
        return img;
    }

    // ---------- fábricas de rótulos ----------

    public static JLabel rotulo(String texto, int tamanho, boolean negrito, Color cor) {
        JLabel l = new JLabel(texto);
        l.setFont(negrito ? negrito(tamanho) : fonte(tamanho));
        l.setForeground(cor);
        return l;
    }

    public static JLabel titulo(String texto) {
        return rotulo(texto, 22, true, TEXTO);
    }

    public static JLabel subtitulo(String texto) {
        return rotulo(texto, 14, false, TEXTO_2);
    }

    public static JLabel secao(String texto) {
        return rotulo(texto, 17, true, TEXTO);
    }

    public static JLabel ajuda(String texto) {
        return rotulo(texto, 13, false, TEXTO_2);
    }

    /** Cor em formato #RRGGBB para usar dentro de texto HTML dos rótulos. */
    public static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    /** Escapa &lt; &gt; &amp; para mostrar texto do usuário dentro de HTML. */
    public static String html(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
