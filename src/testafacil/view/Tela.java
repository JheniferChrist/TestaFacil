package testafacil.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import testafacil.controller.Controladores;
import testafacil.model.Projeto;
import testafacil.model.Usuario;
import testafacil.view.componentes.Campos;
import testafacil.view.componentes.Tema;

/**
 * Base das telas que ficam dentro da janela principal:
 * cabeçalho branco (título, subtítulo e ações à direita) e corpo cinza.
 */
public abstract class Tela extends JPanel {

    protected final JanelaPrincipal janela;
    protected final JPanel acoesTopo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
    protected final JPanel corpo = new JPanel();
    private final JLabel subtitulo;
    private final String nome;

    private JComboBox<Projeto> comboProjeto;
    private boolean sincronizando;

    protected Tela(JanelaPrincipal janela, String titulo, String subtitulo) {
        super(new BorderLayout());
        this.janela = janela;
        this.nome = titulo;
        setBackground(Tema.FUNDO);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(Tema.SUPERFICIE);
        topo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(14, 28, 14, 24)));
        JPanel textos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        textos.setOpaque(false);
        JLabel t = Tema.titulo(titulo);
        this.subtitulo = Tema.subtitulo(subtitulo);
        this.subtitulo.setBorder(BorderFactory.createEmptyBorder(6, 16, 0, 0));
        textos.add(t);
        textos.add(this.subtitulo);
        JPanel esquerda = new JPanel(new java.awt.GridBagLayout());
        esquerda.setOpaque(false);
        esquerda.add(textos);
        topo.add(esquerda, BorderLayout.WEST);
        acoesTopo.setOpaque(false);
        topo.add(acoesTopo, BorderLayout.EAST);
        // Em janelas estreitas o subtítulo some, para não ficar embaixo do seletor de projeto.
        topo.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int necessario = t.getPreferredSize().width + Tela.this.subtitulo.getPreferredSize().width
                        + acoesTopo.getPreferredSize().width + 80;
                Tela.this.subtitulo.setVisible(topo.getWidth() >= necessario);
            }
        });
        add(topo, BorderLayout.NORTH);

        corpo.setBackground(Tema.FUNDO);
        corpo.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 24));
        add(corpo, BorderLayout.CENTER);
    }

    public String getNome() {
        return nome;
    }

    /** Recarrega os dados da tela (ao abrir a tela, ao trocar de projeto e no F5). */
    public abstract void atualizar();

    /** Componente que recebe o foco quando a tela abre. */
    public Component focoInicial() {
        return null;
    }

    /**
     * Atalhos de teclado da tela: "novo" (Ctrl+N), "salvar" (Ctrl+S), "executar" (Ctrl+E),
     * "registrar" (Ctrl+Enter), "passou"/"falhou"/"bloqueado" (Alt+P/F/B) e "cancelar" (Esc).
     */
    public void atalho(String acao) {
    }

    protected void setSubtitulo(String texto) {
        subtitulo.setText(texto);
    }

    protected Usuario usuario() {
        return janela.getUsuario();
    }

    protected Controladores dados() {
        return Controladores.get();
    }

    protected Projeto projeto() {
        return janela.getProjetoAtual();
    }

    /** Seletor "Projeto [Loja Virtual ▾]" do cabeçalho, ligado ao projeto atual da janela. */
    protected JPanel seletorProjeto() {
        comboProjeto = Campos.combo(List.of());
        comboProjeto.setPreferredSize(new java.awt.Dimension(230, Tema.ALTURA_CAMPO + 4));
        comboProjeto.addActionListener(e -> {
            if (!sincronizando && comboProjeto.getSelectedItem() instanceof Projeto) {
                janela.setProjetoAtual((Projeto) comboProjeto.getSelectedItem());
            }
        });
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        JLabel rotulo = Tema.rotulo("Projeto", 15, true, Tema.TEXTO);
        rotulo.setLabelFor(comboProjeto);
        rotulo.setDisplayedMnemonic('j');
        p.add(rotulo);
        p.add(comboProjeto);
        return p;
    }

    /** Atualiza a lista do seletor de projeto (chamar no atualizar() da tela). */
    protected void sincronizarProjeto() {
        if (comboProjeto == null) {
            return;
        }
        List<Projeto> ativos = dados().projetos().listarAtivos();
        janela.ajustarProjetoAtual(ativos);
        sincronizando = true;
        comboProjeto.removeAllItems();
        for (Projeto p : ativos) {
            comboProjeto.addItem(p);
        }
        comboProjeto.setSelectedItem(projeto());
        sincronizando = false;
    }

    // ---------- diálogos padronizados ----------

    protected boolean confirmar(String titulo, String mensagem, String textoSim) {
        Object[] opcoes = {textoSim, "Cancelar"};
        int r = JOptionPane.showOptionDialog(janela, mensagem, titulo, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]);
        return r == 0;
    }

    protected void avisarErro(String mensagem) {
        JOptionPane.showMessageDialog(janela, mensagem, "Não foi possível concluir", JOptionPane.WARNING_MESSAGE);
    }

    /** Texto "Corrija 2 campos para salvar: Título, Passos." para o resumo de erros. */
    protected static String resumoErros(java.util.Map<String, String> erros, java.util.Map<String, String> nomes) {
        StringBuilder sb = new StringBuilder();
        for (String campo : erros.keySet()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append("<b>").append(nomes.getOrDefault(campo, campo)).append("</b>");
        }
        int n = erros.size();
        return "Corrija " + n + (n == 1 ? " campo" : " campos") + " para salvar: " + sb + ".";
    }
}
