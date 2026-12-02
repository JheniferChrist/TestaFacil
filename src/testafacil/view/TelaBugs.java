package testafacil.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import testafacil.controller.BugController;
import testafacil.model.Bug;
import testafacil.model.Perfil;
import testafacil.model.Prioridade;
import testafacil.model.Projeto;
import testafacil.model.StatusBug;
import testafacil.model.Usuario;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Campos;
import testafacil.view.componentes.Cartao;
import testafacil.view.componentes.Chip;
import testafacil.view.componentes.Formatos;
import testafacil.view.componentes.Icone;
import testafacil.view.componentes.LinhaTempo;
import testafacil.view.componentes.ModeloTabela;
import testafacil.view.componentes.Tabelas;
import testafacil.view.componentes.PainelRolavel;
import testafacil.view.componentes.Tema;
import testafacil.view.componentes.TextoQuebrado;

/**
 * Bugs (RF009/RF010): lista filtrada por status, detalhes e ações do bug selecionado.
 * As ações mudam conforme o perfil (RN05 a RN07):
 * Desenvolvedor assume, inicia a correção e marca como resolvido;
 * Analista de QA e Administrador atribuem o responsável; o QA faz o reteste.
 */
public class TelaBugs extends Tela {

    /** Filtro "pendentes" (depende do perfil); null nos botões = todos. */
    private static final Object PENDENTES = new Object();

    private final List<Botao> botoesFiltro = new ArrayList<>();
    private final List<Object> valoresFiltro = new ArrayList<>();
    private final Botao filtroPrioridade = new Botao("", Botao.Estilo.FILTRO);
    private Object filtroStatus = PENDENTES;
    private Prioridade prioridade;

    private final ModeloTabela<Bug> modelo;
    private final JTable tabela;
    private final JLabel contagem = Tema.ajuda(" ");

    // detalhes
    private final JPanel detalhe = new PainelRolavel(new GridBagLayout());
    private final TextoQuebrado tituloBug = new TextoQuebrado(18, true, Tema.TEXTO);
    private final Chip chipStatus = new Chip();
    private final Chip chipPrioridade = new Chip();
    private final TextoQuebrado esperado = valor();
    private final TextoQuebrado obtido = valor();
    private final Botao origem = new Botao(" ", Botao.Estilo.LINK);
    private final TextoQuebrado relator = valor();
    private final TextoQuebrado responsavel = valor();
    private final JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final TextoQuebrado ajudaAcoes = new TextoQuebrado(13, false, Tema.TEXTO_2);
    private final LinhaTempo linhaTempo = new LinhaTempo();
    private final JLabel semSelecao = Tema.rotulo("Selecione um bug na lista para ver os detalhes.", 15, false,
            Tema.TEXTO_2);

    private Bug atual;
    private Bug mostrarAoAbrir;

    public TelaBugs(JanelaPrincipal janela) {
        super(janela, "Bugs", "Defeitos encontrados nos testes");
        acoesTopo.add(seletorProjeto());

        modelo = new ModeloTabela<>(new String[]{"ID", "Título", "Prioridade", "Status"},
                b -> "BUG-" + b.getId(), Bug::getTitulo, Bug::getPrioridade, Bug::getStatus);
        tabela = Tabelas.criar(modelo);
        Tabelas.larguras(tabela, 75, 250, 115, 155);
        tabela.getAccessibleContext().setAccessibleName("Lista de bugs");
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int linha = tabela.getSelectedRow();
                mostrar(linha < 0 ? null : modelo.getLinha(tabela.convertRowIndexToModel(linha)));
            }
        });
        origem.addActionListener(e -> abrirOrigem());
        montar();
    }

    private static TextoQuebrado valor() {
        return new TextoQuebrado(15, false, Tema.TEXTO);
    }

    private void montar() {
        corpo.setLayout(new BorderLayout(20, 0));

        JPanel esquerda = new JPanel(new BorderLayout(0, 12));
        esquerda.setOpaque(false);
        JPanel filtros = new JPanel(new BorderLayout(0, 6));
        filtros.setOpaque(false);
        filtros.add(Tema.rotulo("Mostrar", 14, true, Tema.TEXTO), BorderLayout.NORTH);
        JPanel chips = new JPanel(new testafacil.view.componentes.FluxoQuebrado(6, 6));
        chips.setOpaque(false);
        adicionarFiltro(chips, BugController.nomeDosPendentes(usuario()), PENDENTES);
        for (StatusBug s : StatusBug.values()) {
            adicionarFiltro(chips, s.toString(), s);
        }
        adicionarFiltro(chips, "Todos", null);
        filtroPrioridade.comIcone(Icone.Tipo.X);
        filtroPrioridade.setMarcado(true);
        filtroPrioridade.setToolTipText("Remover o filtro de prioridade");
        filtroPrioridade.addActionListener(e -> {
            prioridade = null;
            atualizar();
        });
        chips.add(filtroPrioridade);
        filtros.add(chips, BorderLayout.CENTER);
        esquerda.add(filtros, BorderLayout.NORTH);
        esquerda.add(Tabelas.emCartao(tabela, contagem, Tema.ajuda("Ordenado por prioridade")), BorderLayout.CENTER);
        corpo.add(esquerda, BorderLayout.CENTER);

        Cartao cartao = new Cartao(new BorderLayout(), 22);
        cartao.setPreferredSize(new Dimension(400, 100));
        detalhe.setOpaque(false);
        montarDetalhe();
        JScrollPane rolagem = new JScrollPane(detalhe, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        cartao.add(rolagem, BorderLayout.CENTER);
        corpo.add(cartao, BorderLayout.EAST);
    }

    private void adicionarFiltro(JPanel chips, String texto, Object valor) {
        Botao b = new Botao(texto, Botao.Estilo.FILTRO);
        b.addActionListener(e -> {
            filtroStatus = valor;
            atualizar();
        });
        botoesFiltro.add(b);
        valoresFiltro.add(valor);
        chips.add(b);
    }

    private void montarDetalhe() {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.weightx = 1;
        int y = 0;
        g.gridy = y++;
        g.insets = new Insets(0, 0, 10, 0);
        detalhe.add(tituloBug, g);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        chips.setOpaque(false);
        chips.add(chipStatus);
        chips.add(javax.swing.Box.createHorizontalStrut(14));
        chips.add(chipPrioridade);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 12, 0);
        detalhe.add(chips, g);

        y = linha(y, "Esperado", esperado);
        y = linha(y, "Obtido", obtido);
        JPanel pOrigem = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pOrigem.setOpaque(false);
        pOrigem.add(origem);
        y = linha(y, "Origem", pOrigem);
        y = linha(y, "Relator", relator);
        y = linha(y, "Responsável", responsavel);

        g.gridx = 0;
        g.gridwidth = 2;
        g.gridy = y++;
        g.insets = new Insets(8, 0, 14, 0);
        detalhe.add(new JSeparator(), g);
        acoes.setOpaque(false);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 8, 0);
        detalhe.add(acoes, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        detalhe.add(ajudaAcoes, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        detalhe.add(new JSeparator(), g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 8, 0);
        detalhe.add(Tema.rotulo("Histórico", 15, true, Tema.TEXTO), g);
        g.gridy = y++;
        detalhe.add(linhaTempo, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 0, 0);
        detalhe.add(semSelecao, g);
        g.gridy = y;
        g.weighty = 1;
        JPanel sobra = new JPanel();
        sobra.setOpaque(false);
        detalhe.add(sobra, g);
    }

    private int linha(int y, String nome, Component valor) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(3, 0, 5, 14);
        JLabel r = Tema.rotulo(nome, 15, false, Tema.TEXTO_2);
        r.setPreferredSize(new Dimension(108, r.getPreferredSize().height));
        detalhe.add(r, g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(3, 0, 5, 0);
        detalhe.add(valor, g);
        return y + 1;
    }

    // ---------- dados ----------

    /** Chamado antes de abrir a tela: mostra um bug ou já aplica filtros. */
    void mostrarAoAbrir(Bug bug, StatusBug status, Prioridade prio) {
        mostrarAoAbrir = bug;
        if (bug != null) {
            filtroStatus = null;
            prioridade = null;
        } else {
            filtroStatus = status;
            prioridade = prio;
        }
    }

    @Override
    public void atualizar() {
        sincronizarProjeto();
        Bug manter = mostrarAoAbrir != null ? mostrarAoAbrir : atual;
        mostrarAoAbrir = null;
        Projeto p = projeto();
        List<Bug> lista;
        if (p == null) {
            lista = List.of();
        } else if (filtroStatus == PENDENTES) {
            lista = new ArrayList<>(dados().bugs().listarPendentes(p, usuario()));
            if (prioridade != null) {
                lista.removeIf(b -> b.getPrioridade() != prioridade);
            }
        } else {
            lista = dados().bugs().listar(p, (StatusBug) filtroStatus, prioridade);
        }
        for (int i = 0; i < botoesFiltro.size(); i++) {
            Object v = valoresFiltro.get(i);
            botoesFiltro.get(i).setMarcado(v == filtroStatus);
            if (v == PENDENTES) {
                int n = p == null ? 0 : dados().bugs().listarPendentes(p, usuario()).size();
                botoesFiltro.get(i).setText(BugController.nomeDosPendentes(usuario()) + " (" + n + ")");
            }
        }
        filtroPrioridade.setVisible(prioridade != null);
        if (prioridade != null) {
            filtroPrioridade.setText("Prioridade: " + prioridade);
        }
        botoesFiltro.forEach(Botao::revalidate);

        modelo.setLinhas(lista);
        contagem.setText(lista.size() + (lista.size() == 1 ? " bug" : " bugs")
                + (filtroStatus == PENDENTES && usuario().temPerfil(Perfil.DESENVOLVEDOR) ? " atribuídos a você" : ""));
        int i = modelo.indiceDe(manter);
        if (i < 0 && !lista.isEmpty()) {
            i = 0;
        }
        if (i >= 0) {
            tabela.setRowSelectionInterval(i, i);
            tabela.scrollRectToVisible(tabela.getCellRect(i, 0, true));
            mostrar(modelo.getLinha(i));
        } else {
            mostrar(null);
        }
    }

    private void mostrar(Bug b) {
        atual = b;
        boolean tem = b != null;
        for (Component c : detalhe.getComponents()) {
            c.setVisible(tem);
        }
        semSelecao.setVisible(!tem);
        if (!tem) {
            return;
        }
        tituloBug.setTexto("BUG-" + b.getId() + " · " + b.getTitulo());
        chipStatus.status(b.getStatus());
        chipPrioridade.prioridade(b.getPrioridade());
        esperado.setTexto(vazioComoTraco(b.getEsperado()));
        obtido.setTexto(vazioComoTraco(b.getObtido()));
        if (b.getExecucaoOrigem() != null) {
            origem.setText(b.getExecucaoOrigem().getCasoTeste().getCodigo() + " · execução de "
                    + Formatos.quando(b.getExecucaoOrigem().getDataHora()));
            origem.setVisible(true);
        } else {
            origem.setVisible(false);
        }
        relator.setTexto(b.getRelator() == null ? "—" : b.getRelator().getNome());
        responsavel.setTexto(b.getResponsavel() == null ? "Ninguém ainda" : b.getResponsavel().getNome());
        montarAcoes(b);
        linhaTempo.setEventos(dados().bugs().historico(b));
        detalhe.revalidate();
        detalhe.repaint();
    }

    private static String vazioComoTraco(String texto) {
        return texto == null || texto.isEmpty() ? "—" : texto;
    }

    /** Monta os botões de ação conforme o perfil e o status do bug (RN05 a RN07). */
    private void montarAcoes(Bug b) {
        acoes.removeAll();
        Usuario u = usuario();
        StatusBug s = b.getStatus();
        String ajuda;
        if (s == StatusBug.FECHADO) {
            ajuda = "Bug fechado: não muda mais de status.";
        } else if (u.temPerfil(Perfil.DESENVOLVEDOR)) {
            if (b.getResponsavel() == null) {
                Botao assumir = new Botao("Assumir bug", Botao.Estilo.PRIMARIO).comIcone(Icone.Tipo.PESSOA);
                assumir.addActionListener(e -> executar(() -> dados().bugs().atribuirResponsavel(b, u, u),
                        "Bug assumido.", "O BUG-" + b.getId() + " agora é seu."));
                acoes.add(assumir);
                ajuda = "Este bug ainda não tem responsável.";
            } else if (u.equals(b.getResponsavel())) {
                Botao iniciar = new Botao("Iniciar correção", Botao.Estilo.PRIMARIO).comIcone(Icone.Tipo.MEIO_CIRCULO);
                iniciar.setEnabled(s == StatusBug.ABERTO);
                iniciar.addActionListener(e -> executar(
                        () -> dados().bugs().alterarStatus(b, StatusBug.EM_CORRECAO, u),
                        "Correção iniciada.", "O BUG-" + b.getId() + " está em correção."));
                Botao resolvido = new Botao("Marcar resolvido",
                        s == StatusBug.EM_CORRECAO ? Botao.Estilo.PRIMARIO : Botao.Estilo.SECUNDARIO)
                        .comIcone(Icone.Tipo.CHECK);
                resolvido.setEnabled(s == StatusBug.EM_CORRECAO);
                resolvido.addActionListener(e -> executar(
                        () -> dados().bugs().alterarStatus(b, StatusBug.RESOLVIDO, u),
                        "Bug resolvido.", "O BUG-" + b.getId() + " aguarda o reteste do QA."));
                acoes.add(iniciar);
                acoes.add(javax.swing.Box.createHorizontalStrut(10));
                acoes.add(resolvido);
                ajuda = s == StatusBug.RESOLVIDO ? "Aguardando o reteste do Analista de QA."
                        : "\"Marcar resolvido\" libera depois de iniciar a correção. Fechar e reabrir é feito pelo QA no reteste.";
            } else {
                ajuda = "Este bug está com " + b.getResponsavel().getNome() + ".";
            }
        } else if (s == StatusBug.RESOLVIDO) {
            if (u.temPerfil(Perfil.ANALISTA_QA)) {
                Botao reteste = new Botao("Fazer reteste", Botao.Estilo.PRIMARIO).comIcone(Icone.Tipo.PLAY);
                reteste.addActionListener(e -> janela.executarCaso(b.getExecucaoOrigem().getCasoTeste()));
                reteste.setEnabled(b.getExecucaoOrigem() != null);
                acoes.add(reteste);
                ajuda = "No reteste, se o caso passar o bug é fechado; se falhar, é reaberto.";
            } else {
                ajuda = "Aguardando o reteste do Analista de QA.";
            }
        } else {
            JComboBox<Usuario> devs = Campos.combo(dados().usuarios().listarDesenvolvedoresAtivos());
            devs.setSelectedItem(b.getResponsavel());
            devs.setPreferredSize(new Dimension(190, Tema.ALTURA_CAMPO + 4));
            devs.getAccessibleContext().setAccessibleName("Desenvolvedor responsável");
            Botao atribuir = new Botao("Atribuir", Botao.Estilo.PRIMARIO).comIcone(Icone.Tipo.PESSOA);
            atribuir.addActionListener(e -> {
                Usuario dev = (Usuario) devs.getSelectedItem();
                executar(() -> dados().bugs().atribuirResponsavel(b, dev, u), "Responsável definido.",
                        "O BUG-" + b.getId() + " foi atribuído para " + (dev == null ? "" : Tema.html(dev.getNome())) + ".");
            });
            acoes.add(devs);
            acoes.add(javax.swing.Box.createHorizontalStrut(10));
            acoes.add(atribuir);
            ajuda = "Só desenvolvedor ativo pode ser responsável. Status é mudado pelo responsável.";
        }
        ajudaAcoes.setTexto(ajuda);
        acoes.revalidate();
        acoes.repaint();
    }

    private void executar(Runnable acao, String titulo, String mensagem) {
        try {
            acao.run();
            janela.toast(true, titulo, mensagem, null, null);
            atualizar();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            avisarErro(ex.getMessage());
        }
    }

    private void abrirOrigem() {
        if (atual == null || atual.getExecucaoOrigem() == null) {
            return;
        }
        janela.verCaso(atual.getExecucaoOrigem().getCasoTeste());
    }

    @Override
    public Component focoInicial() {
        return tabela;
    }
}
