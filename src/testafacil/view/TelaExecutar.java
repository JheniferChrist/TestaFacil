package testafacil.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import testafacil.controller.ValidacaoException;
import testafacil.model.Bug;
import testafacil.model.CasoTeste;
import testafacil.model.Execucao;
import testafacil.model.Projeto;
import testafacil.model.ResultadoExecucao;
import testafacil.model.StatusBug;
import testafacil.view.componentes.Aviso;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Campos;
import testafacil.view.componentes.Cartao;
import testafacil.view.componentes.Chip;
import testafacil.view.componentes.Formatos;
import testafacil.view.componentes.Icone;
import testafacil.view.componentes.ModeloTabela;
import testafacil.view.componentes.Tabelas;
import testafacil.view.componentes.PainelRolavel;
import testafacil.view.componentes.Tema;
import testafacil.view.componentes.TextoQuebrado;

/**
 * Executar Teste (RF007/RF008): fila de casos à esquerda, detalhes e resultado à direita.
 * Alt+P / Alt+F / Alt+B escolhem o resultado; Ctrl+Enter registra e passa para o próximo caso.
 * Aplica RN02 (observação obrigatória), RN03 (bug automático) e RN04 (reteste).
 */
public class TelaExecutar extends Tela {

    private final ModeloTabela<CasoTeste> modeloFila;
    private final JTable fila;
    private final JLabel contagemFila = Tema.ajuda(" ");
    private final Aviso avisoReteste = new Aviso(Aviso.Tipo.INFO);

    private final TextoQuebrado tituloCaso = new TextoQuebrado(19, true, Tema.TEXTO);
    private final Chip prioridade = new Chip();
    private final TextoQuebrado preCondicao = valor();
    private final TextoQuebrado passos = valor();
    private final TextoQuebrado esperado = valor();

    private final Botao bPassou = botaoResultado("Passou", "Alt+P", Icone.Tipo.CHECK, Tema.PASSOU, Tema.PASSOU_FUNDO);
    private final Botao bFalhou = botaoResultado("Falhou", "Alt+F", Icone.Tipo.X, Tema.FALHOU, Tema.FALHOU_FUNDO);
    private final Botao bBloqueado = botaoResultado("Bloqueado", "Alt+B", Icone.Tipo.ALERTA, Tema.BLOQUEADO,
            Tema.BLOQUEADO_FUNDO);
    private final JLabel erroResultado = Campos.mensagemErro();
    private final JLabel rotuloObs = new JLabel();
    private final JTextArea observacao = Campos.area();
    private final JScrollPane rolObs = Campos.rolagem(observacao, 3);
    private final JLabel erroObs = Campos.mensagemErro();
    private final Botao registrar = new Botao("Registrar execução", "Ctrl+Enter", Botao.Estilo.PRIMARIO);

    private final ModeloTabela<Execucao> modeloHistorico;
    private final JPanel painelDireito = new PainelRolavel(new GridBagLayout());
    private final JPanel vazio = new JPanel(new GridBagLayout());

    private ResultadoExecucao resultado;
    private CasoTeste atual;
    /** Último resultado de cada caso (id -> resultado), lido do banco junto com a fila. */
    private Map<Integer, ResultadoExecucao> ultimos = Map.of();
    private CasoTeste selecionarAoAbrir;

    public TelaExecutar(JanelaPrincipal janela) {
        super(janela, "Executar Teste", "Registre o resultado de cada caso");
        acoesTopo.add(seletorProjeto());

        modeloFila = new ModeloTabela<>(new String[]{"Caso", "Última"},
                c -> c.getCodigo() + " " + c.getTitulo(),
                c -> {
                    ResultadoExecucao r = ultimos.get(c.getId());
                    return r == null ? Tabelas.NAO_EXECUTADO : r;
                });
        fila = Tabelas.criar(modeloFila);
        Tabelas.larguras(fila, 210, 165);
        fila.getAccessibleContext().setAccessibleName("Fila de casos de teste");
        fila.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregar(selecionadoNaFila());
            }
        });

        modeloHistorico = new ModeloTabela<>(new String[]{"Quando", "Resultado", "Testador", "Observação", "Bug"},
                ex -> Formatos.quando(ex.getDataHora()),
                Execucao::getResultado,
                ex -> Formatos.primeiroNome(ex.getTestador().getNome()),
                ex -> ex.getObservacao() == null ? "—" : ex.getObservacao(),
                ex -> ex.getBugGerado() == null ? "" : "BUG-" + ex.getBugGerado().getId());

        bPassou.addActionListener(e -> escolher(ResultadoExecucao.PASSOU));
        bFalhou.addActionListener(e -> escolher(ResultadoExecucao.FALHOU));
        bBloqueado.addActionListener(e -> escolher(ResultadoExecucao.BLOQUEADO));
        registrar.addActionListener(e -> registrar());
        montar();
    }

    private static TextoQuebrado valor() {
        return new TextoQuebrado(15, false, Tema.TEXTO);
    }

    /** O atalho fica na dica (tooltip) e na legenda abaixo dos botões, para caber em telas menores. */
    private static Botao botaoResultado(String texto, String atalho, Icone.Tipo icone,
                                        java.awt.Color cor, java.awt.Color fundo) {
        Botao b = new Botao(texto, Botao.Estilo.RESULTADO).comIcone(icone).comDestaque(cor, fundo);
        b.setToolTipText(texto + " (" + atalho + ")");
        b.getAccessibleContext().setAccessibleName(texto + ", atalho " + atalho);
        return b;
    }

    private void montar() {
        // Fila com 42% da largura e detalhes com 58% (proporcional ao tamanho da janela).
        corpo.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;

        // ----- esquerda: fila -----
        JPanel esquerda = new JPanel(new BorderLayout(0, 16));
        esquerda.setOpaque(false);
        esquerda.setPreferredSize(new Dimension(10, 100));
        esquerda.setMinimumSize(new Dimension(10, 100));
        esquerda.add(Tabelas.emCartao(fila, contagemFila, Tema.ajuda("Setas: trocar caso")), BorderLayout.CENTER);
        avisoReteste.setVisible(false);
        esquerda.add(avisoReteste, BorderLayout.SOUTH);
        gc.gridx = 0;
        gc.weightx = 0.42;
        gc.insets = new Insets(0, 0, 0, 20);
        corpo.add(esquerda, gc);

        // ----- direita: detalhes, resultado e histórico -----
        painelDireito.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(0, 0, 16, 0);
        g.gridy = 0;
        painelDireito.add(criarDetalhes(), g);
        g.gridy = 1;
        painelDireito.add(criarResultado(), g);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 0, 0);
        painelDireito.add(criarHistorico(), g);
        g.gridy = 3;
        g.weighty = 1;
        JPanel sobra = new JPanel();
        sobra.setOpaque(false);
        painelDireito.add(sobra, g);

        JScrollPane rolagem = new JScrollPane(painelDireito, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(Tema.FUNDO);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);

        vazio.setOpaque(false);
        vazio.add(Tema.rotulo("Nenhum caso ativo neste projeto para executar.", 16, false, Tema.TEXTO_2));

        JPanel direita = new JPanel(new java.awt.CardLayout());
        direita.setOpaque(false);
        direita.add(rolagem, "caso");
        direita.add(vazio, "vazio");
        direita.setPreferredSize(new Dimension(10, 100));
        direita.setMinimumSize(new Dimension(10, 100));
        gc.gridx = 1;
        gc.weightx = 0.58;
        gc.insets = new Insets(0, 0, 0, 0);
        corpo.add(direita, gc);
    }

    private Cartao criarDetalhes() {
        Cartao c = new Cartao(new GridBagLayout(), 20);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0;
        g.gridx = 0;
        g.weightx = 1;
        g.gridwidth = 2;
        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(tituloCaso, BorderLayout.CENTER);
        prioridade.setFont(Tema.fonte(16));
        topo.add(prioridade, BorderLayout.EAST);
        g.insets = new Insets(0, 0, 12, 0);
        c.add(topo, g);
        linhaDetalhe(c, g, 1, "Pré-condição", preCondicao);
        linhaDetalhe(c, g, 2, "Passos", passos);
        linhaDetalhe(c, g, 3, "Esperado", esperado);
        return c;
    }

    private void linhaDetalhe(JPanel c, GridBagConstraints g, int linha, String nome, TextoQuebrado valor) {
        g.gridy = linha;
        g.gridwidth = 1;
        g.gridx = 0;
        g.weightx = 0;
        g.insets = new Insets(4, 0, 6, 16);
        JLabel r = Tema.rotulo(nome, 15, false, Tema.TEXTO_2);
        r.setPreferredSize(new Dimension(104, r.getPreferredSize().height));
        r.setVerticalAlignment(JLabel.TOP);
        c.add(r, g);
        g.gridx = 1;
        g.weightx = 1;
        g.insets = new Insets(4, 0, 6, 0);
        c.add(valor, g);
    }

    private Cartao criarResultado() {
        Cartao c = new Cartao(new GridBagLayout(), 20);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.gridy = 0;
        g.insets = new Insets(0, 0, 12, 0);
        c.add(Tema.secao("Resultado"), g);
        JPanel botoes = new JPanel(new GridLayout(1, 3, 14, 0));
        botoes.setOpaque(false);
        botoes.add(bPassou);
        botoes.add(bFalhou);
        botoes.add(bBloqueado);
        botoes.getAccessibleContext().setAccessibleName("Resultado da execução");
        g.gridy = 1;
        g.insets = new Insets(0, 0, 4, 0);
        c.add(botoes, g);
        g.gridy = 2;
        g.insets = new Insets(2, 0, 2, 0);
        c.add(Tema.ajuda("Atalhos: Alt+P Passou · Alt+F Falhou · Alt+B Bloqueado"), g);
        g.gridy = 3;
        g.insets = new Insets(0, 0, 10, 0);
        c.add(erroResultado, g);
        rotuloObs.setFont(Tema.negrito(14));
        rotuloObs.setLabelFor(observacao);
        rotuloObs.setDisplayedMnemonic('O');
        g.gridy = 4;
        g.insets = new Insets(0, 0, 6, 0);
        c.add(rotuloObs, g);
        g.gridy = 5;
        g.insets = new Insets(0, 0, 4, 0);
        c.add(rolObs, g);
        g.gridy = 6;
        c.add(erroObs, g);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoes.setOpaque(false);
        Botao pular = new Botao("Pular caso", Botao.Estilo.SECUNDARIO);
        pular.setToolTipText("Vai para o próximo caso sem registrar resultado");
        pular.addActionListener(e -> proximo());
        acoes.add(pular);
        acoes.add(registrar);
        g.gridy = 7;
        g.insets = new Insets(10, 0, 0, 0);
        c.add(acoes, g);
        return c;
    }

    private Cartao criarHistorico() {
        Cartao c = new Cartao(new BorderLayout(0, 10), 20);
        c.add(Tema.secao("Histórico deste caso"), BorderLayout.NORTH);
        JTable t = Tabelas.criar(modeloHistorico);
        Tabelas.larguras(t, 110, 130, 90, 300, 70);
        t.getAccessibleContext().setAccessibleName("Histórico de execuções do caso");
        Cartao tabela = Tabelas.emCartao(t, null, null);
        tabela.setPreferredSize(new Dimension(300, 200));
        c.add(tabela, BorderLayout.CENTER);
        return c;
    }

    // ---------- dados ----------

    /** Chamado antes de abrir a tela (botão "Executar" da lista, Ctrl+E, reteste). */
    void selecionarAoAbrir(CasoTeste caso) {
        this.selecionarAoAbrir = caso;
    }

    @Override
    public void atualizar() {
        sincronizarProjeto();
        CasoTeste manter = selecionarAoAbrir != null ? selecionarAoAbrir : atual;
        selecionarAoAbrir = null;
        Projeto p = projeto();
        List<CasoTeste> casos = p == null ? List.of() : dados().testes().listarCasosAtivos(p);
        ultimos = p == null ? Map.of() : dados().testes().ultimosResultados(p);
        modeloFila.setLinhas(casos);
        contagemFila.setText(casos.size() + (casos.size() == 1 ? " caso na fila" : " casos na fila"));
        java.awt.CardLayout cl = (java.awt.CardLayout) ((JPanel) vazio.getParent()).getLayout();
        cl.show(vazio.getParent(), casos.isEmpty() ? "vazio" : "caso");
        int i = modeloFila.indiceDe(manter);
        if (i < 0 && !casos.isEmpty()) {
            i = 0;
        }
        if (i >= 0) {
            fila.setRowSelectionInterval(i, i);
            fila.scrollRectToVisible(fila.getCellRect(i, 0, true));
            carregar(modeloFila.getLinha(i));
        } else {
            atual = null;
            avisoReteste.setVisible(false);
        }
    }

    private CasoTeste selecionadoNaFila() {
        int linha = fila.getSelectedRow();
        return linha < 0 ? null : modeloFila.getLinha(fila.convertRowIndexToModel(linha));
    }

    private void carregar(CasoTeste c) {
        if (c == null) {
            return;
        }
        boolean outroCaso = !c.equals(atual);
        atual = c;
        tituloCaso.setTexto(c.getCodigo() + " · " + c.getTitulo());
        prioridade.prioridade(c.getPrioridade());
        preCondicao.setTexto(c.getPreCondicao() == null ? "—" : c.getPreCondicao());
        passos.setHtml(Formatos.passosNumerados(c.getPassos()));
        esperado.setTexto(c.getResultadoEsperado());
        if (outroCaso) {
            escolher(null);
            observacao.setText("");
            limparErros();
        }
        modeloHistorico.setLinhas(dados().testes().listarExecucoes(c));
        mostrarAvisoReteste(c);
    }

    /** Explica antes de registrar o que vai acontecer com o bug ligado ao caso (RN03/RN04). */
    private void mostrarAvisoReteste(CasoTeste c) {
        Bug resolvido = dados().bugs().buscarResolvidoDoCaso(c);
        Bug pendente = dados().bugs().buscarPendenteDoCaso(c);
        if (resolvido != null) {
            avisoReteste.setTipo(Aviso.Tipo.INFO);
            avisoReteste.setTexto("<b>" + c.getCodigo() + "</b> tem o <b>BUG-" + resolvido.getId()
                    + "</b> resolvido aguardando reteste. Se passar, o bug será <b>fechado</b>; se falhar, será <b>reaberto</b>.");
            avisoReteste.setVisible(true);
        } else if (pendente != null) {
            avisoReteste.setTipo(Aviso.Tipo.ALERTA);
            avisoReteste.setTexto("<b>" + c.getCodigo() + "</b> tem o <b>BUG-" + pendente.getId() + "</b> "
                    + pendente.getStatus().toString().toLowerCase()
                    + ". Uma nova falha será ligada a esse bug, sem abrir outro.");
            avisoReteste.setVisible(true);
        } else {
            avisoReteste.setVisible(false);
        }
    }

    private void escolher(ResultadoExecucao r) {
        resultado = r;
        bPassou.setMarcado(r == ResultadoExecucao.PASSOU);
        bFalhou.setMarcado(r == ResultadoExecucao.FALHOU);
        bBloqueado.setMarcado(r == ResultadoExecucao.BLOQUEADO);
        boolean obrigatoria = r == ResultadoExecucao.FALHOU || r == ResultadoExecucao.BLOQUEADO;
        rotuloObs.setText("<html>Observação" + (obrigatoria ? "" : " (obrigatória quando falha ou bloqueia)")
                + (obrigatoria ? " <font color='" + Tema.hex(Tema.FALHOU) + "'>* obrigatória</font>" : "") + "</html>");
        if (r != null) {
            Campos.erro(bPassou, erroResultado, null);
        }
        if (r == ResultadoExecucao.PASSOU) {
            Campos.erro(rolObs, erroObs, null);
        }
    }

    private void registrar() {
        if (atual == null) {
            return;
        }
        limparErros();
        Bug resolvidoAntes = dados().bugs().buscarResolvidoDoCaso(atual);
        Bug pendenteAntes = dados().bugs().buscarPendenteDoCaso(atual);
        try {
            Execucao ex = dados().testes().executar(atual, usuario(), resultado, observacao.getText());
            avisarResultado(ex, resolvidoAntes, pendenteAntes);
            proximo();
        } catch (ValidacaoException e) {
            Map<String, String> erros = e.getErros();
            if (erros.containsKey("resultado")) {
                erroResultado.setText(erros.get("resultado"));
                erroResultado.setVisible(true);
                bPassou.requestFocusInWindow();
            }
            if (erros.containsKey("observacao")) {
                Campos.erro(rolObs, erroObs, erros.get("observacao"));
                observacao.requestFocusInWindow();
            }
        } catch (IllegalStateException e) {
            avisarErro(e.getMessage());
        }
    }

    private void avisarResultado(Execucao ex, Bug resolvidoAntes, Bug pendenteAntes) {
        Bug bug = ex.getBugGerado();
        String msg;
        if (bug == null) {
            msg = "<b>" + ex.getCasoTeste().getCodigo() + "</b> marcado como " + ex.getResultado() + ".";
        } else if (bug.equals(resolvidoAntes) && bug.getStatus() == StatusBug.FECHADO) {
            msg = "O <b>BUG-" + bug.getId() + "</b> passou no reteste e foi fechado.";
        } else if (bug.equals(resolvidoAntes)) {
            msg = "O <b>BUG-" + bug.getId() + "</b> foi reaberto e voltou para "
                    + Tema.html(bug.getResponsavel() == null ? "a fila" : bug.getResponsavel().getNome()) + ".";
        } else if (bug.equals(pendenteAntes)) {
            msg = "A falha foi ligada ao <b>BUG-" + bug.getId() + "</b>, que ainda está "
                    + bug.getStatus().toString().toLowerCase() + ".";
        } else {
            msg = "O <b>BUG-" + bug.getId() + "</b> foi aberto automaticamente.";
        }
        janela.toast(true, "Execução registrada.", msg, bug == null ? null : "Ver bug",
                bug == null ? null : () -> janela.abrirBug(bug));
    }

    /** Vai para o próximo caso da fila (volta ao início no fim). */
    private void proximo() {
        int total = modeloFila.getRowCount();
        if (total == 0) {
            return;
        }
        int i = (Math.max(fila.getSelectedRow(), -1) + 1) % total;
        atual = null; // força limpar resultado e observação mesmo se a fila tiver um caso só
        ultimos = dados().testes().ultimosResultados(projeto());
        modeloFila.fireTableDataChanged();
        fila.setRowSelectionInterval(i, i);
        fila.scrollRectToVisible(fila.getCellRect(i, 0, true));
        carregar(modeloFila.getLinha(i));
        SwingUtilities.invokeLater(bPassou::requestFocusInWindow);
    }

    private void limparErros() {
        erroResultado.setVisible(false);
        Campos.erro(rolObs, erroObs, null);
    }

    @Override
    public void atalho(String acao) {
        switch (acao) {
            case "passou":
                escolher(ResultadoExecucao.PASSOU);
                break;
            case "falhou":
                escolher(ResultadoExecucao.FALHOU);
                observacao.requestFocusInWindow();
                break;
            case "bloqueado":
                escolher(ResultadoExecucao.BLOQUEADO);
                observacao.requestFocusInWindow();
                break;
            case "registrar":
                registrar();
                break;
            default:
                break;
        }
    }

    @Override
    public Component focoInicial() {
        return bPassou;
    }
}
