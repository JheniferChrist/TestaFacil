package testafacil.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import testafacil.controller.Controladores;
import testafacil.model.Bug;
import testafacil.model.CasoTeste;
import testafacil.model.Perfil;
import testafacil.model.Prioridade;
import testafacil.model.Projeto;
import testafacil.model.StatusBug;
import testafacil.model.Usuario;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Icone;
import testafacil.view.componentes.Tema;
import testafacil.view.componentes.Toast;

/**
 * Janela principal: menu lateral (conforme o perfil) e as telas trocadas por CardLayout.
 * Também guarda o usuário logado e o projeto escolhido, que valem para todas as telas.
 */
public class JanelaPrincipal extends JFrame {

    public static final String PAINEL = "painel";
    public static final String PROJETOS = "projetos";
    public static final String CASOS = "casos";
    public static final String EXECUTAR = "executar";
    public static final String BUGS = "bugs";
    public static final String USUARIOS = "usuarios";

    private final Usuario usuario;
    private Projeto projetoAtual;

    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final Map<String, Tela> telas = new LinkedHashMap<>();
    private final Map<String, ItemMenu> itens = new LinkedHashMap<>();
    private String chaveAtual;

    private TelaCasos telaCasos;
    private TelaExecutar telaExecutar;
    private TelaBugs telaBugs;

    public JanelaPrincipal(Usuario usuario) {
        super("TestaFácil");
        this.usuario = usuario;
        // Abre no projeto ativo com mais casos de teste (onde está o trabalho do dia a dia).
        java.util.Map<Integer, Integer> casos = Controladores.get().projetos().contarCasosPorProjeto();
        this.projetoAtual = Controladores.get().projetos().listarAtivos().stream()
                .max(java.util.Comparator.comparingInt((Projeto p) -> casos.getOrDefault(p.getId(), 0)))
                .orElse(null);

        setIconImage(Tema.iconeApp());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 700));
        setLocationRelativeTo(null);

        criarTelas();
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(criarMenuLateral(), BorderLayout.WEST);
        raiz.add(conteudo, BorderLayout.CENTER);
        setContentPane(raiz);
        registrarAtalhos();
        irPara(PAINEL);
    }

    // ---------- perfis e telas ----------

    /** Telas liberadas para cada perfil (RF001). */
    public boolean permitido(String chave) {
        Perfil p = usuario.getPerfil();
        switch (chave) {
            case PROJETOS:
            case USUARIOS:
                return p == Perfil.ADMINISTRADOR;
            case EXECUTAR:
                return p == Perfil.ANALISTA_QA;
            default:
                return true;
        }
    }

    private void criarTelas() {
        telaCasos = new TelaCasos(this);
        telaExecutar = new TelaExecutar(this);
        telaBugs = new TelaBugs(this);
        adicionar(PAINEL, new TelaPainel(this));
        adicionar(PROJETOS, new TelaProjetos(this));
        adicionar(CASOS, telaCasos);
        adicionar(EXECUTAR, telaExecutar);
        adicionar(BUGS, telaBugs);
        adicionar(USUARIOS, new TelaUsuarios(this));
    }

    private void adicionar(String chave, Tela tela) {
        if (permitido(chave)) {
            telas.put(chave, tela);
            conteudo.add(tela, chave);
        }
    }

    /** Abre uma tela do menu. */
    public void irPara(String chave) {
        Tela tela = telas.get(chave);
        if (tela == null) {
            Toast.mostrar(getRootPane(), false, "Tela não disponível",
                    "O perfil " + usuario.getPerfil() + " não tem acesso a esta tela.", null, null);
            return;
        }
        chaveAtual = chave;
        cartoes.show(conteudo, chave);
        setTitle("TestaFácil — " + tela.getNome());
        for (Map.Entry<String, ItemMenu> e : itens.entrySet()) {
            e.getValue().setSelecionado(e.getKey().equals(chave));
        }
        tela.atualizar();
        Component foco = tela.focoInicial();
        if (foco != null) {
            SwingUtilities.invokeLater(foco::requestFocusInWindow);
        }
    }

    public Tela telaAtual() {
        return telas.get(chaveAtual);
    }

    // ---------- navegação entre telas com contexto ----------

    /** Abre "Executar Teste" já com o caso escolhido (botão Executar, Ctrl+E, reteste). */
    public void executarCaso(CasoTeste caso) {
        if (!permitido(EXECUTAR)) {
            Toast.mostrar(getRootPane(), false, "Só o Analista de QA executa testes", null, null, null);
            return;
        }
        projetoAtual = caso.getProjeto();
        telaExecutar.selecionarAoAbrir(caso);
        irPara(EXECUTAR);
    }

    /** Abre "Bugs" mostrando o bug escolhido. */
    public void abrirBug(Bug bug) {
        projetoAtual = bug.getProjeto();
        telaBugs.mostrarAoAbrir(bug, null, null);
        irPara(BUGS);
    }

    /** Abre "Bugs" já filtrada (cliques nos números do Painel). */
    public void abrirBugs(StatusBug status, Prioridade prioridade) {
        telaBugs.mostrarAoAbrir(null, status, prioridade);
        irPara(BUGS);
    }

    /** Abre "Casos de Teste" filtrada pela última execução (cliques nos indicadores do Painel). */
    public void abrirCasos(Object filtroUltimaExecucao) {
        telaCasos.filtrarAoAbrir(filtroUltimaExecucao);
        irPara(CASOS);
    }

    /** Abre o caso de teste no formulário (edição ou só leitura, conforme o perfil). */
    public void verCaso(CasoTeste caso) {
        DialogoCaso.abrir(this, caso, null);
        Tela atual = telaAtual();
        if (atual != null) {
            atual.atualizar();
        }
    }

    // ---------- estado compartilhado ----------

    public Usuario getUsuario() {
        return usuario;
    }

    public Projeto getProjetoAtual() {
        return projetoAtual;
    }

    /**
     * Confere o projeto atual com a lista de ativos lida do banco: se ele foi inativado,
     * passa para o primeiro ativo; se foi renomeado, usa a versão nova.
     */
    void ajustarProjetoAtual(List<Projeto> ativos) {
        int i = ativos.indexOf(projetoAtual);
        projetoAtual = i >= 0 ? ativos.get(i) : ativos.isEmpty() ? null : ativos.get(0);
    }

    public void setProjetoAtual(Projeto projeto) {
        if (projeto != null && !projeto.equals(projetoAtual)) {
            projetoAtual = projeto;
            telaAtual().atualizar();
        }
    }

    public void toast(boolean sucesso, String titulo, String mensagemHtml, String link, Runnable acao) {
        Toast.mostrar(getRootPane(), sucesso, titulo, mensagemHtml, link, acao);
    }

    private void sair() {
        Object[] opcoes = {"Sair", "Cancelar"};
        int r = JOptionPane.showOptionDialog(this, "Deseja sair do TestaFácil?", "Sair",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        if (r == 0) {
            dispose();
            new TelaLogin().setVisible(true);
        }
    }

    // ---------- atalhos de teclado ----------

    private void registrarAtalhos() {
        JRootPane raiz = getRootPane();
        String[] ordem = {PAINEL, PROJETOS, CASOS, EXECUTAR, BUGS, USUARIOS};
        for (int i = 0; i < ordem.length; i++) {
            String chave = ordem[i];
            if (permitido(chave)) {
                atalho(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, InputEvent.CTRL_DOWN_MASK), () -> irPara(chave));
            }
        }
        atalho(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK), this::sair);
        atalho(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), () -> telaAtual().atualizar());
        atalhoTela(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "novo");
        atalhoTela(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "salvar");
        atalhoTela(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK), "executar");
        atalhoTela(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK), "registrar");
        atalhoTela(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.ALT_DOWN_MASK), "passou");
        atalhoTela(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.ALT_DOWN_MASK), "falhou");
        atalhoTela(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.ALT_DOWN_MASK), "bloqueado");
        atalhoTela(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelar");
    }

    private void atalhoTela(JRootPane raiz, KeyStroke tecla, String acao) {
        atalho(raiz, tecla, () -> telaAtual().atalho(acao));
    }

    private static void atalho(JRootPane raiz, KeyStroke tecla, Runnable r) {
        String nome = "atalho-" + tecla;
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(tecla, nome);
        raiz.getActionMap().put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        });
    }

    // ---------- menu lateral ----------

    private JPanel criarMenuLateral() {
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(Tema.PRIMARIA_ESCURA);
        lateral.setPreferredSize(new Dimension(240, 100));
        lateral.setBorder(BorderFactory.createEmptyBorder(22, 12, 18, 12));

        JPanel marca = new JPanel();
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setOpaque(false);
        marca.setBorder(BorderFactory.createEmptyBorder(0, 10, 18, 0));
        marca.add(Tema.rotulo("TestaFácil", 23, true, Color.WHITE));
        marca.add(Tema.rotulo("Gestão de testes", 14, false, new Color(0xC9D5E6)));
        lateral.add(marca, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.getAccessibleContext().setAccessibleName("Menu principal");
        adicionarItem(menu, PAINEL, "Painel", Icone.Tipo.GRADE, "Ctrl+1");
        adicionarItem(menu, PROJETOS, "Projetos", Icone.Tipo.DOCUMENTO, "Ctrl+2");
        adicionarItem(menu, CASOS, "Casos de Teste", Icone.Tipo.LISTA, "Ctrl+3");
        adicionarItem(menu, EXECUTAR, "Executar Teste", Icone.Tipo.PLAY, "Ctrl+4");
        adicionarItem(menu, BUGS, "Bugs", Icone.Tipo.ASTERISCO, "Ctrl+5");
        adicionarItem(menu, USUARIOS, "Usuários", Icone.Tipo.PESSOA, "Ctrl+6");
        lateral.add(menu, BorderLayout.CENTER);

        JPanel pe = new JPanel();
        pe.setLayout(new BoxLayout(pe, BoxLayout.Y_AXIS));
        pe.setOpaque(false);
        pe.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x2E5288)),
                BorderFactory.createEmptyBorder(14, 10, 0, 0)));
        pe.add(Tema.rotulo(usuario.getNome(), 15, true, Color.WHITE));
        pe.add(Tema.rotulo(usuario.getPerfil().toString(), 14, false, new Color(0xC9D5E6)));
        Botao sair = new Botao("Sair (Ctrl+Q)", Botao.Estilo.LINK);
        sair.setForeground(Color.WHITE);
        sair.addActionListener(e -> sair());
        JPanel linhaSair = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        linhaSair.setOpaque(false);
        linhaSair.setAlignmentX(Component.LEFT_ALIGNMENT);
        linhaSair.add(sair);
        pe.add(linhaSair);
        lateral.add(pe, BorderLayout.SOUTH);
        return lateral;
    }

    private void adicionarItem(JPanel menu, String chave, String texto, Icone.Tipo icone, String atalho) {
        if (!permitido(chave)) {
            return;
        }
        ItemMenu item = new ItemMenu(texto, icone, atalho, () -> irPara(chave));
        itens.put(chave, item);
        menu.add(item);
        menu.add(Box.createVerticalStrut(6));
    }

    /** Item do menu lateral: clicável e acessível pelo teclado (Tab + Enter ou Espaço). */
    private static class ItemMenu extends JPanel {

        private final JLabel icone = new JLabel();
        private final JLabel texto;
        private final JLabel atalho;
        private final Icone desenho;
        private boolean selecionado;
        private boolean sobre;

        ItemMenu(String nome, Icone.Tipo tipo, String teclas, Runnable acao) {
            super(new BorderLayout(14, 0));
            setOpaque(false);
            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            desenho = new Icone(tipo, 16, Color.WHITE);
            icone.setIcon(desenho);
            texto = Tema.rotulo(nome, 15, false, Color.WHITE);
            atalho = Tema.rotulo(teclas, 12, false, new Color(0xC9D5E6));
            add(icone, BorderLayout.WEST);
            add(texto, BorderLayout.CENTER);
            add(atalho, BorderLayout.EAST);
            getAccessibleContext().setAccessibleName(nome + ", atalho " + teclas);
            setToolTipText(nome + " (" + teclas + ")");

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    acao.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    sobre = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sobre = false;
                    repaint();
                }
            });
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) { repaint(); }

                @Override
                public void focusLost(FocusEvent e) { repaint(); }
            });
            getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "abrir");
            getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "abrir");
            getActionMap().put("abrir", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    acao.run();
                }
            });
        }

        void setSelecionado(boolean s) {
            selecionado = s;
            Color cor = s ? Tema.PRIMARIA : Color.WHITE;
            desenho.setCor(cor);
            texto.setForeground(cor);
            texto.setFont(s ? Tema.negrito(15) : Tema.fonte(15));
            atalho.setForeground(s ? Tema.TEXTO_2 : new Color(0xC9D5E6));
            getAccessibleContext().setAccessibleDescription(s ? "tela atual" : null);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
            if (selecionado) {
                g2.setColor(Color.WHITE);
                g2.fill(forma);
            } else if (sobre) {
                g2.setColor(new Color(0x23497E));
                g2.fill(forma);
            }
            if (isFocusOwner()) {
                g2.setColor(new Color(0xC9A6F2));
                g2.setStroke(new BasicStroke(2.5f));
                g2.draw(forma);
            }
            g2.dispose();
        }
    }
}
