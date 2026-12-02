package testafacil.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import testafacil.model.CasoTeste;
import testafacil.model.Perfil;
import testafacil.model.Prioridade;
import testafacil.model.Projeto;
import testafacil.model.ResultadoExecucao;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Campos;
import testafacil.view.componentes.Icone;
import testafacil.view.componentes.ModeloTabela;
import testafacil.view.componentes.Tabelas;
import testafacil.view.componentes.Tema;

/**
 * Casos de Teste (RF006): lista do projeto com filtros e a última execução de cada caso.
 * Duplo clique ou Enter abre o caso; Ctrl+N cria; Ctrl+E executa o selecionado (QA).
 */
public class TelaCasos extends Tela {

    private static final String TODAS = "Todas";
    private static final String NAO_EXECUTADO = "Não executado";

    private final Campos.CampoTexto busca = Campos.texto("Código ou título...");
    private final JComboBox<Object> filtroPrioridade = Campos.combo(
            List.of(TODAS, Prioridade.ALTA, Prioridade.MEDIA, Prioridade.BAIXA));
    private final JComboBox<Object> filtroUltima = Campos.combo(
            List.of(TODAS, ResultadoExecucao.PASSOU, ResultadoExecucao.FALHOU, ResultadoExecucao.BLOQUEADO,
                    NAO_EXECUTADO));
    private final JCheckBox mostrarInativos = new JCheckBox("Mostrar inativos");
    private final ModeloTabela<CasoTeste> modelo;
    private final JTable tabela;
    private final JLabel contagem = Tema.ajuda(" ");
    private final Botao novo = new Botao("Novo caso", "Ctrl+N", Botao.Estilo.PRIMARIO).comIcone(Icone.Tipo.MAIS);
    private boolean aplicandoFiltro;
    /** Casos e últimos resultados lidos do banco no atualizar(); os filtros trabalham sobre eles. */
    private List<CasoTeste> todos = List.of();
    private java.util.Map<Integer, ResultadoExecucao> ultimos = java.util.Map.of();

    public TelaCasos(JanelaPrincipal janela) {
        super(janela, "Casos de Teste", "");
        acoesTopo.add(seletorProjeto());
        novo.addActionListener(e -> novoCaso());
        novo.setVisible(podeEditar());
        acoesTopo.add(novo);

        modelo = new ModeloTabela<>(new String[]{"Código", "Título", "Prioridade", "Última execução", "Autor", "Ações"},
                CasoTeste::getCodigo,
                c -> c.isAtivo() ? c.getTitulo() : c.getTitulo() + " (inativo)",
                CasoTeste::getPrioridade,
                c -> {
                    ResultadoExecucao r = ultimos.get(c.getId());
                    return r == null ? Tabelas.NAO_EXECUTADO : r;
                },
                c -> c.getAutor().getNome(),
                this::acaoDaLinha);
        tabela = Tabelas.criar(modelo);
        Tabelas.larguras(tabela, 90, 300, 110, 170, 140, 150);
        Tabelas.linhasApagadas(tabela, linha -> !modelo.getLinha(linha).isAtivo());
        Tabelas.aoAbrir(tabela, linha -> abrir(modelo.getLinha(linha)));
        Tabelas.aoClicarAcao(tabela, linha -> {
            CasoTeste c = modelo.getLinha(linha);
            if (podeExecutar() && c.isAtivo()) {
                janela.executarCaso(c);
            } else {
                abrir(c);
            }
        });
        tabela.getAccessibleContext().setAccessibleName("Lista de casos de teste");
        montar();
    }

    private void montar() {
        corpo.setLayout(new BorderLayout(0, 14));

        JPanel filtros = new JPanel(new GridBagLayout());
        filtros.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(0, 0, 6, 16);
        g.gridy = 0;
        filtros.add(Campos.rotulo("Buscar", false, busca), g);
        filtros.add(Campos.rotulo("Prioridade", false, filtroPrioridade), g);
        filtros.add(Campos.rotulo("Última execução", false, filtroUltima), g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 0, 16);
        busca.setPreferredSize(new java.awt.Dimension(220, Tema.ALTURA_CAMPO + 4));
        busca.setMinimumSize(new java.awt.Dimension(160, Tema.ALTURA_CAMPO + 4));
        filtros.add(busca, g);
        filtros.add(filtroPrioridade, g);
        filtroUltima.setPreferredSize(new java.awt.Dimension(170, Tema.ALTURA_CAMPO + 4));
        filtros.add(filtroUltima, g);
        mostrarInativos.setOpaque(false);
        mostrarInativos.setFont(Tema.fonte(14));
        mostrarInativos.setMnemonic('i');
        filtros.add(mostrarInativos, g);
        Botao limpar = new Botao("Limpar filtros", Botao.Estilo.SECUNDARIO);
        limpar.addActionListener(e -> limparFiltros());
        filtros.add(limpar, g);
        g.weightx = 1;
        JPanel sobra = new JPanel();
        sobra.setOpaque(false);
        filtros.add(sobra, g);
        corpo.add(filtros, BorderLayout.NORTH);

        String dica = podeExecutar() ? "Duplo clique ou Enter: editar · Ctrl+E: executar o selecionado"
                : podeEditar() ? "Duplo clique ou Enter: editar" : "Duplo clique ou Enter: ver detalhes";
        corpo.add(Tabelas.emCartao(tabela, contagem, Tema.ajuda(dica)), BorderLayout.CENTER);
        JLabel rodape = Tema.ajuda("Casos inativos ficam ocultos; marque \"Mostrar inativos\" para vê-los.");
        rodape.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        corpo.add(rodape, BorderLayout.SOUTH);

        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrar(); }

            @Override
            public void removeUpdate(DocumentEvent e) { filtrar(); }

            @Override
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        filtroPrioridade.addActionListener(e -> filtrar());
        filtroUltima.addActionListener(e -> filtrar());
        mostrarInativos.addActionListener(e -> filtrar());
    }

    private boolean podeEditar() {
        return !usuario().temPerfil(Perfil.DESENVOLVEDOR);
    }

    private boolean podeExecutar() {
        return usuario().temPerfil(Perfil.ANALISTA_QA);
    }

    private Tabelas.Acao acaoDaLinha(CasoTeste c) {
        if (podeExecutar() && c.isAtivo()) {
            return new Tabelas.Acao("Executar", Icone.Tipo.PLAY);
        }
        return podeEditar() ? new Tabelas.Acao("Editar", null) : new Tabelas.Acao("Ver", null);
    }

    /** Chamado pelo Painel: abre a tela já filtrada pela última execução. */
    void filtrarAoAbrir(Object filtro) {
        aplicandoFiltro = true;
        busca.setText("");
        filtroPrioridade.setSelectedItem(TODAS);
        mostrarInativos.setSelected(false);
        filtroUltima.setSelectedItem(filtro == Tabelas.NAO_EXECUTADO ? NAO_EXECUTADO : filtro);
        aplicandoFiltro = false;
    }

    private void limparFiltros() {
        aplicandoFiltro = true;
        busca.setText("");
        filtroPrioridade.setSelectedItem(TODAS);
        filtroUltima.setSelectedItem(TODAS);
        mostrarInativos.setSelected(false);
        aplicandoFiltro = false;
        filtrar();
        busca.requestFocusInWindow();
    }

    @Override
    public void atualizar() {
        sincronizarProjeto();
        Projeto p = projeto();
        todos = p == null ? List.of() : dados().testes().listarCasos(p);
        ultimos = p == null ? java.util.Map.of() : dados().testes().ultimosResultados(p);
        filtrar();
    }

    private void filtrar() {
        if (aplicandoFiltro) {
            return;
        }
        CasoTeste selecionado = selecionado();
        Projeto p = projeto();
        long ativos = todos.stream().filter(CasoTeste::isAtivo).count();
        setSubtitulo((p == null ? "Nenhum projeto ativo" : p.getNome()) + " · " + ativos + " casos ativos");

        String termo = busca.getText().trim().toLowerCase();
        Object prioridade = filtroPrioridade.getSelectedItem();
        Object ultima = filtroUltima.getSelectedItem();
        List<CasoTeste> filtrados = todos.stream()
                .filter(c -> mostrarInativos.isSelected() || c.isAtivo())
                .filter(c -> termo.isEmpty() || c.getCodigo().toLowerCase().contains(termo)
                        || c.getTitulo().toLowerCase().contains(termo))
                .filter(c -> TODAS.equals(prioridade) || c.getPrioridade() == prioridade)
                .filter(c -> {
                    if (TODAS.equals(ultima)) {
                        return true;
                    }
                    ResultadoExecucao r = ultimos.get(c.getId());
                    return NAO_EXECUTADO.equals(ultima) ? r == null : r == ultima;
                })
                .sorted(Comparator.comparing(CasoTeste::getCodigo))
                .collect(Collectors.toList());
        modelo.setLinhas(filtrados);
        contagem.setText("Mostrando " + filtrados.size() + " de " + (mostrarInativos.isSelected() ? todos.size() : ativos));
        int i = modelo.indiceDe(selecionado);
        if (i >= 0) {
            tabela.setRowSelectionInterval(i, i);
        } else if (!filtrados.isEmpty()) {
            tabela.setRowSelectionInterval(0, 0);
        }
    }

    private CasoTeste selecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : modelo.getLinha(tabela.convertRowIndexToModel(linha));
    }

    private void novoCaso() {
        if (!podeEditar() || projeto() == null) {
            return;
        }
        CasoTeste criado = DialogoCaso.abrir(janela, null, projeto());
        atualizar();
        selecionar(criado);
    }

    private void abrir(CasoTeste c) {
        if (c == null) {
            return;
        }
        DialogoCaso.abrir(janela, c, null);
        atualizar();
        selecionar(c);
    }

    private void selecionar(CasoTeste c) {
        int i = modelo.indiceDe(c);
        if (i >= 0) {
            tabela.setRowSelectionInterval(i, i);
            tabela.scrollRectToVisible(tabela.getCellRect(i, 0, true));
        }
    }

    @Override
    public void atalho(String acao) {
        if ("novo".equals(acao)) {
            novoCaso();
        } else if ("executar".equals(acao) && podeExecutar() && selecionado() != null && selecionado().isAtivo()) {
            janela.executarCaso(selecionado());
        }
    }

    @Override
    public Component focoInicial() {
        return tabela;
    }
}
