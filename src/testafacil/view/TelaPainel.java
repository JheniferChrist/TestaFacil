package testafacil.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import testafacil.model.Bug;
import testafacil.model.Execucao;
import testafacil.model.Prioridade;
import testafacil.model.Projeto;
import testafacil.model.ResultadoExecucao;
import testafacil.model.StatusBug;
import testafacil.view.componentes.BarraAprovacao;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Cartao;
import testafacil.view.componentes.Formatos;
import testafacil.view.componentes.Icone;
import testafacil.view.componentes.ModeloTabela;
import testafacil.view.componentes.Tabelas;
import testafacil.view.componentes.Tema;

/**
 * Painel de Resultados (RF011): indicadores do projeto, barra de aprovação,
 * bugs em aberto por prioridade e últimas execuções.
 */
public class TelaPainel extends Tela {

    private final Indicador passou = new Indicador("Passou", Icone.Tipo.CHECK, Tema.PASSOU, ResultadoExecucao.PASSOU);
    private final Indicador falhou = new Indicador("Falhou", Icone.Tipo.X, Tema.FALHOU, ResultadoExecucao.FALHOU);
    private final Indicador bloqueado = new Indicador("Bloqueado", Icone.Tipo.ALERTA, Tema.BLOQUEADO,
            ResultadoExecucao.BLOQUEADO);
    private final Indicador naoExecutado = new Indicador("Não executado", Icone.Tipo.CIRCULO, Tema.NEUTRO,
            Tabelas.NAO_EXECUTADO);
    private final JLabel tituloAprovacao = new JLabel();
    private final BarraAprovacao barra = new BarraAprovacao();

    private static final StatusBug[] COLUNAS_STATUS = {StatusBug.ABERTO, StatusBug.EM_CORRECAO, StatusBug.RESOLVIDO};
    private final ModeloTabela<Prioridade> modeloBugs;
    private final JTable tabelaBugs;
    private final ModeloTabela<Execucao> modeloExecucoes;
    private final JTable tabelaExecucoes;
    private List<Bug> bugsDoProjeto = List.of();

    public TelaPainel(JanelaPrincipal janela) {
        super(janela, "Painel de Resultados", "Situação dos testes do projeto");
        acoesTopo.add(seletorProjeto());
        Botao atualizar = new Botao("Atualizar", "F5", Botao.Estilo.SECUNDARIO).comIcone(Icone.Tipo.ATUALIZAR);
        atualizar.addActionListener(e -> atualizar());
        acoesTopo.add(atualizar);

        modeloBugs = new ModeloTabela<>(new String[]{"Prioridade", "Aberto", "Correção", "Resolvido"},
                p -> p, p -> contar(p, StatusBug.ABERTO), p -> contar(p, StatusBug.EM_CORRECAO),
                p -> contar(p, StatusBug.RESOLVIDO));
        tabelaBugs = Tabelas.criar(modeloBugs);
        Tabelas.larguras(tabelaBugs, 125, 80, 100, 100);
        tabelaBugs.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tabelaBugs.setToolTipText("Clique em um número para abrir a lista de bugs já filtrada");
        tabelaBugs.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                abrirBugsDaCelula(tabelaBugs.rowAtPoint(e.getPoint()), tabelaBugs.columnAtPoint(e.getPoint()));
            }
        });
        tabelaBugs.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    e.consume();
                    int col = Math.max(1, tabelaBugs.getSelectedColumn());
                    abrirBugsDaCelula(tabelaBugs.getSelectedRow(), col);
                }
            }
        });

        modeloExecucoes = new ModeloTabela<>(new String[]{"Caso", "Resultado", "Testador", "Quando"},
                ex -> ex.getCasoTeste().getCodigo() + " " + ex.getCasoTeste().getTitulo(),
                Execucao::getResultado,
                ex -> Formatos.primeiroNome(ex.getTestador().getNome()),
                ex -> Formatos.quando(ex.getDataHora()));
        tabelaExecucoes = Tabelas.criar(modeloExecucoes);
        Tabelas.larguras(tabelaExecucoes, 290, 150, 100, 110);
        Tabelas.aoAbrir(tabelaExecucoes, linha -> {
            Execucao ex = modeloExecucoes.getLinha(linha);
            if (janela.permitido(JanelaPrincipal.EXECUTAR)) {
                janela.executarCaso(ex.getCasoTeste());
            } else {
                janela.verCaso(ex.getCasoTeste());
            }
        });

        montar();
    }

    private void montar() {
        corpo.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.BOTH;
        g.weightx = 1;

        JPanel indicadores = new JPanel(new GridLayout(1, 4, 18, 0));
        indicadores.setOpaque(false);
        indicadores.add(passou);
        indicadores.add(falhou);
        indicadores.add(bloqueado);
        indicadores.add(naoExecutado);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 18, 0);
        corpo.add(indicadores, g);

        Cartao aprovacao = new Cartao(new BorderLayout(0, 12), 18);
        tituloAprovacao.setFont(Tema.negrito(17));
        tituloAprovacao.setForeground(Tema.TEXTO);
        aprovacao.add(tituloAprovacao, BorderLayout.NORTH);
        barra.setMinimumSize(new java.awt.Dimension(200, 32));
        aprovacao.add(barra, BorderLayout.CENTER);
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        legenda.setOpaque(false);
        legenda.add(itemLegenda("Passou", Tema.PASSOU));
        legenda.add(itemLegenda("Falhou", Tema.FALHOU));
        legenda.add(itemLegenda("Bloqueado", Tema.BLOQUEADO));
        legenda.add(itemLegenda("Não executado", Tema.NEUTRO));
        aprovacao.add(legenda, BorderLayout.SOUTH);
        g.gridy = 1;
        corpo.add(aprovacao, g);

        Cartao cBugs = new Cartao(new BorderLayout(0, 12), 18);
        cBugs.add(Tema.secao("Bugs em aberto por prioridade"), BorderLayout.NORTH);
        Cartao tabela = Tabelas.emCartao(tabelaBugs, null, null);
        tabela.setPreferredSize(new java.awt.Dimension(300, 186));
        JPanel envolve = new JPanel(new BorderLayout(0, 10));
        envolve.setOpaque(false);
        envolve.add(tabela, BorderLayout.NORTH);
        envolve.add(Tema.ajuda("Clique em um número para abrir a lista de bugs já filtrada."), BorderLayout.CENTER);
        cBugs.add(envolve, BorderLayout.CENTER);
        // Largura preferida pequena nos dois cartões: o espaço é dividido pelos pesos (42% / 58%).
        cBugs.setPreferredSize(new java.awt.Dimension(10, 300));
        cBugs.setMinimumSize(new java.awt.Dimension(10, 200));
        g.gridy = 2;
        g.gridwidth = 1;
        g.weightx = 0.46;
        g.weighty = 1;
        g.insets = new Insets(0, 0, 0, 18);
        corpo.add(cBugs, g);

        Cartao cExec = new Cartao(new BorderLayout(0, 12), 18);
        cExec.add(Tema.secao("Últimas execuções"), BorderLayout.NORTH);
        cExec.add(Tabelas.emCartao(tabelaExecucoes, null, null), BorderLayout.CENTER);
        cExec.setPreferredSize(new java.awt.Dimension(10, 300));
        cExec.setMinimumSize(new java.awt.Dimension(10, 200));
        g.gridx = 1;
        g.weightx = 0.54;
        g.insets = new Insets(0, 0, 0, 0);
        corpo.add(cExec, g);
    }

    private JLabel itemLegenda(String texto, Color cor) {
        JLabel l = Tema.rotulo(texto, 14, false, Tema.TEXTO_2);
        l.setIcon(new Icone(Icone.Tipo.QUADRADO, 16, cor));
        l.setIconTextGap(6);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 22));
        return l;
    }

    @Override
    public void atualizar() {
        sincronizarProjeto();
        Projeto p = projeto();
        List<testafacil.model.CasoTeste> casos = p == null ? List.of() : dados().testes().listarCasosAtivos(p);
        Map<ResultadoExecucao, Integer> r = p == null ? Map.of() : dados().testes().resumo(p);
        int ativos = casos.size();
        int qPassou = r.getOrDefault(ResultadoExecucao.PASSOU, 0);
        int qFalhou = r.getOrDefault(ResultadoExecucao.FALHOU, 0);
        int qBloq = r.getOrDefault(ResultadoExecucao.BLOQUEADO, 0);
        int executados = qPassou + qFalhou + qBloq;
        int qNao = ativos - executados;
        bugsDoProjeto = p == null ? List.of() : dados().bugs().listar(p, null);
        long bugsPendentes = bugsDoProjeto.stream().filter(b -> b.getStatus() != StatusBug.FECHADO).count();

        passou.definir(qPassou, Formatos.percentual(qPassou, ativos) + "% dos casos ativos");
        falhou.definir(qFalhou, Formatos.percentual(qFalhou, ativos) + "% · " + bugsPendentes
                + (bugsPendentes == 1 ? " bug em aberto" : " bugs em aberto"));
        bloqueado.definir(qBloq, Formatos.percentual(qBloq, ativos) + "% · aguardando ambiente");
        naoExecutado.definir(qNao, Formatos.percentual(qNao, ativos) + "% · pendentes");

        int aprov = Formatos.percentual(qPassou, executados);
        tituloAprovacao.setText("<html>Aprovação: " + aprov + "% dos casos executados passaram "
                + "<font color='" + Tema.hex(Tema.TEXTO_2) + "' style='font-weight:normal'>(" + qPassou + " de "
                + executados + " executados · " + ativos + " casos ativos)</font></html>");
        barra.setValores(qPassou, qFalhou, qBloq, qNao);

        modeloBugs.setLinhas(List.of(Prioridade.ALTA, Prioridade.MEDIA, Prioridade.BAIXA));
        modeloExecucoes.setLinhas(p == null ? List.of() : dados().testes().ultimasExecucoes(p, 8));
    }

    private int contar(Prioridade p, StatusBug s) {
        return (int) bugsDoProjeto.stream().filter(b -> b.getPrioridade() == p && b.getStatus() == s).count();
    }

    private void abrirBugsDaCelula(int linha, int coluna) {
        if (linha < 0 || coluna < 1) {
            return;
        }
        janela.abrirBugs(COLUNAS_STATUS[coluna - 1], modeloBugs.getLinha(linha));
    }

    /** Cartão de indicador com faixa colorida; clicar abre os casos com aquele resultado. */
    private class Indicador extends Cartao {

        private final JLabel numero = Tema.rotulo("0", 34, true, Tema.TEXTO);
        private final JLabel detalhe = Tema.rotulo(" ", 13, false, Tema.TEXTO_2);
        private final String nome;

        Indicador(String nome, Icone.Tipo icone, Color cor, Object filtro) {
            super(new BorderLayout(0, 2), 0);
            this.nome = nome;
            comFaixa(cor);
            setBorder(BorderFactory.createEmptyBorder(18, 18, 14, 18));
            JLabel t = Tema.rotulo(nome, 15, true, cor);
            t.setIcon(new Icone(icone, 15, cor));
            t.setIconTextGap(6);
            add(t, BorderLayout.NORTH);
            add(numero, BorderLayout.CENTER);
            add(detalhe, BorderLayout.SOUTH);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Ver os casos de teste com \"" + nome + "\"");
            setFocusable(true);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    janela.abrirCasos(filtro);
                }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                        janela.abrirCasos(filtro);
                    }
                }
            });
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    comCores(Tema.SUPERFICIE, Tema.FOCO);
                    repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    comCores(Tema.SUPERFICIE, Tema.BORDA);
                    repaint();
                }
            });
        }

        void definir(int valor, String texto) {
            numero.setText(String.valueOf(valor));
            detalhe.setText(texto);
            getAccessibleContext().setAccessibleName(nome + ": " + valor + ", " + texto);
        }
    }
}
