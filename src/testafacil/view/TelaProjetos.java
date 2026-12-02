package testafacil.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import testafacil.controller.ValidacaoException;
import testafacil.model.Projeto;
import testafacil.view.componentes.Aviso;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Campos;
import testafacil.view.componentes.Cartao;
import testafacil.view.componentes.Icone;
import testafacil.view.componentes.ModeloTabela;
import testafacil.view.componentes.Tabelas;
import testafacil.view.componentes.Tema;

/**
 * Projetos (RF003/RF004, só Administrador): lista com busca e situação, e formulário ao lado.
 * Selecionar uma linha carrega o projeto para edição; Ctrl+N começa um novo; Ctrl+S salva.
 */
public class TelaProjetos extends Tela {

    private static final Map<String, String> NOMES = Map.of("nome", "Nome", "descricao", "Descrição");

    private final Campos.CampoTexto busca = Campos.texto("Nome do projeto...");
    private final Botao fAtivos = new Botao("Ativos", Botao.Estilo.FILTRO);
    private final Botao fInativos = new Botao("Inativos", Botao.Estilo.FILTRO);
    private final Botao fTodos = new Botao("Todos", Botao.Estilo.FILTRO);
    private Boolean situacao = true;

    private final ModeloTabela<Projeto> modelo;
    private final JTable tabela;
    private final JLabel contagem = Tema.ajuda(" ");

    private final JLabel tituloForm = Tema.secao(" ");
    private final Aviso aviso = new Aviso(Aviso.Tipo.ERRO);
    private final Campos.CampoTexto nome = Campos.texto("Ex.: Loja Virtual");
    private final JTextArea descricao = Campos.area();
    private final JScrollPane rolDescricao = Campos.rolagem(descricao, 3);
    private final JLabel erroNome = Campos.mensagemErro();
    private final JLabel erroDescricao = Campos.mensagemErro();
    private final Botao inativar = new Botao("Inativar", Botao.Estilo.PERIGO);

    private Projeto emEdicao;      // null = novo projeto
    private boolean carregando;
    /** Contagens lidas do banco a cada atualização da lista (id do projeto -> quantidade). */
    private Map<Integer, Integer> casosPorProjeto = Map.of();
    private Map<Integer, Integer> bugsPorProjeto = Map.of();

    public TelaProjetos(JanelaPrincipal janela) {
        super(janela, "Projetos", "Sistemas que estão sendo testados");
        Botao novo = new Botao("Novo projeto", "Ctrl+N", Botao.Estilo.PRIMARIO).comIcone(Icone.Tipo.MAIS);
        novo.addActionListener(e -> novo());
        acoesTopo.add(novo);

        modelo = new ModeloTabela<>(new String[]{"Nome", "Descrição", "Casos", "Bugs", "Situação"},
                Projeto::getNome,
                p -> p.getDescricao() == null ? "" : p.getDescricao(),
                p -> casosPorProjeto.getOrDefault(p.getId(), 0),
                p -> bugsPorProjeto.getOrDefault(p.getId(), 0),
                Projeto::isAtivo);
        tabela = Tabelas.criar(modelo);
        Tabelas.larguras(tabela, 160, 210, 80, 70, 115);
        tabela.getAccessibleContext().setAccessibleName("Lista de projetos");
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !carregando) {
                int linha = tabela.getSelectedRow();
                if (linha >= 0) {
                    editar(modelo.getLinha(tabela.convertRowIndexToModel(linha)));
                }
            }
        });
        Tabelas.aoAbrir(tabela, linha -> nome.requestFocusInWindow());
        montar();
    }

    private void montar() {
        corpo.setLayout(new BorderLayout(20, 0));

        JPanel esquerda = new JPanel(new BorderLayout(0, 14));
        esquerda.setOpaque(false);
        JPanel filtros = new JPanel(new GridBagLayout());
        filtros.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.gridy = 0;
        g.insets = new Insets(0, 0, 6, 18);
        filtros.add(Campos.rotulo("Buscar", false, busca), g);
        filtros.add(Tema.rotulo("Situação", 14, true, Tema.TEXTO), g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 0, 18);
        busca.setPreferredSize(new Dimension(200, Tema.ALTURA_CAMPO + 4));
        busca.setMinimumSize(new Dimension(160, Tema.ALTURA_CAMPO + 4));
        filtros.add(busca, g);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        chips.add(fAtivos);
        chips.add(fInativos);
        chips.add(fTodos);
        filtros.add(chips, g);
        g.weightx = 1;
        JPanel sobra = new JPanel();
        sobra.setOpaque(false);
        filtros.add(sobra, g);
        esquerda.add(filtros, BorderLayout.NORTH);
        esquerda.add(Tabelas.emCartao(tabela, contagem, Tema.ajuda("Setas: navegar · Enter: editar")),
                BorderLayout.CENTER);
        corpo.add(esquerda, BorderLayout.CENTER);
        corpo.add(criarFormulario(), BorderLayout.EAST);

        fAtivos.addActionListener(e -> filtrarSituacao(true));
        fInativos.addActionListener(e -> filtrarSituacao(false));
        fTodos.addActionListener(e -> filtrarSituacao(null));
        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { carregarLista(); }

            @Override
            public void removeUpdate(DocumentEvent e) { carregarLista(); }

            @Override
            public void changedUpdate(DocumentEvent e) { carregarLista(); }
        });
    }

    private JPanel criarFormulario() {
        Cartao c = new Cartao(new GridBagLayout(), 22);
        c.setPreferredSize(new Dimension(410, 100));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.weightx = 1;
        int y = 0;
        g.gridy = y++;
        g.insets = new Insets(0, 0, 12, 0);
        c.add(tituloForm, g);
        aviso.setVisible(false);
        g.gridy = y++;
        c.add(aviso, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 6, 0);
        c.add(Campos.rotulo("Nome", true, nome), g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 4, 0);
        c.add(nome, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 10, 0);
        c.add(erroNome, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 6, 0);
        c.add(Campos.rotulo("Descrição", false, rolDescricao), g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 4, 0);
        c.add(rolDescricao, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 12, 0);
        c.add(erroDescricao, g);
        Aviso info = new Aviso(Aviso.Tipo.INFO);
        info.setTexto("Projetos com casos de teste não são excluídos: use <b>Inativar</b> para manter o histórico.");
        g.gridy = y++;
        g.insets = new Insets(0, 0, 16, 0);
        c.add(info, g);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        botoes.setOpaque(false);
        inativar.addActionListener(e -> alternarSituacao());
        Botao cancelar = new Botao("Cancelar", "Esc", Botao.Estilo.SECUNDARIO);
        cancelar.addActionListener(e -> cancelar());
        Botao salvar = new Botao("Salvar", "Ctrl+S", Botao.Estilo.PRIMARIO);
        salvar.addActionListener(e -> salvar());
        botoes.add(inativar);
        botoes.add(cancelar);
        botoes.add(salvar);
        g.gridy = y++;
        g.insets = new Insets(0, -8, 0, -3);
        c.add(botoes, g);
        g.gridy = y;
        g.weighty = 1;
        JPanel sobra = new JPanel();
        sobra.setOpaque(false);
        c.add(sobra, g);
        return c;
    }

    // ---------- lista ----------

    private void filtrarSituacao(Boolean s) {
        situacao = s;
        carregarLista();
    }

    @Override
    public void atualizar() {
        carregarLista();
    }

    private void carregarLista() {
        fAtivos.setMarcado(Boolean.TRUE.equals(situacao));
        fInativos.setMarcado(Boolean.FALSE.equals(situacao));
        fTodos.setMarcado(situacao == null);
        List<Projeto> lista = dados().projetos().listar(situacao, busca.getText());
        casosPorProjeto = dados().projetos().contarCasosPorProjeto();
        bugsPorProjeto = dados().bugs().contarEmAbertoPorProjeto();
        carregando = true;
        modelo.setLinhas(lista);
        carregando = false;
        contagem.setText(lista.size() + (lista.size() == 1 ? " projeto" : " projetos"));
        int i = modelo.indiceDe(emEdicao);
        if (emEdicao == null && tituloForm.getText().startsWith("Novo")) {
            return; // mantém o formulário de novo projeto aberto
        }
        if (i < 0 && !lista.isEmpty()) {
            i = 0;
        }
        if (i >= 0) {
            tabela.setRowSelectionInterval(i, i);
            editar(modelo.getLinha(i));
        } else {
            novo();
        }
    }

    // ---------- formulário ----------

    private void editar(Projeto p) {
        emEdicao = p;
        limparErros();
        tituloForm.setText("Editar projeto");
        nome.setText(p.getNome());
        descricao.setText(p.getDescricao() == null ? "" : p.getDescricao());
        inativar.setVisible(true);
        inativar.setText(p.isAtivo() ? "Inativar" : "Reativar");
    }

    private void novo() {
        emEdicao = null;
        limparErros();
        tabela.clearSelection();
        tituloForm.setText("Novo projeto");
        nome.setText("");
        descricao.setText("");
        inativar.setVisible(false);
        nome.requestFocusInWindow();
    }

    private void cancelar() {
        limparErros();
        if (emEdicao != null) {
            editar(emEdicao);
        } else {
            tituloForm.setText(" ");
            carregarLista();
        }
    }

    private void salvar() {
        limparErros();
        try {
            if (emEdicao == null) {
                emEdicao = dados().projetos().cadastrar(nome.getText(), descricao.getText(), usuario());
                janela.toast(true, "Projeto criado.", "<b>" + Tema.html(emEdicao.getNome())
                        + "</b> já aparece na escolha de projeto das outras telas.", null, null);
                if (Boolean.FALSE.equals(situacao)) {
                    situacao = true;
                }
            } else {
                dados().projetos().atualizar(emEdicao, nome.getText(), descricao.getText(), usuario());
                janela.toast(true, "Alterações salvas.", "Projeto <b>" + Tema.html(emEdicao.getNome())
                        + "</b> atualizado.", null, null);
            }
            tituloForm.setText("Editar projeto");
            carregarLista();
        } catch (ValidacaoException ex) {
            Map<String, String> erros = ex.getErros();
            Campos.erro(nome, erroNome, erros.get("nome"));
            Campos.erro(rolDescricao, erroDescricao, erros.get("descricao"));
            aviso.setTexto(resumoErros(erros, NOMES));
            aviso.setVisible(true);
            (erros.containsKey("nome") ? nome : descricao).requestFocusInWindow();
        } catch (IllegalStateException ex) {
            avisarErro(ex.getMessage());
        }
    }

    private void alternarSituacao() {
        if (emEdicao == null) {
            return;
        }
        boolean ativar = !emEdicao.isAtivo();
        if (!ativar && !confirmar("Inativar projeto", "Inativar o projeto " + emEdicao.getNome() + "?\n"
                + "Ele sai da escolha de projeto e seus casos não podem mais ser executados.\n"
                + "O histórico de testes e bugs continua guardado.", "Inativar")) {
            return;
        }
        dados().projetos().alterarAtivo(emEdicao, ativar, usuario());
        janela.toast(true, ativar ? "Projeto reativado." : "Projeto inativado.",
                "<b>" + Tema.html(emEdicao.getNome()) + "</b> " + (ativar ? "voltou a ficar disponível." : "foi inativado."),
                null, null);
        carregarLista();
    }

    private void limparErros() {
        Campos.erro(nome, erroNome, null);
        Campos.erro(rolDescricao, erroDescricao, null);
        aviso.setVisible(false);
    }

    @Override
    public void atalho(String acao) {
        if ("novo".equals(acao)) {
            novo();
        } else if ("salvar".equals(acao)) {
            salvar();
        } else if ("cancelar".equals(acao)) {
            cancelar();
        }
    }

    @Override
    public Component focoInicial() {
        return tabela;
    }
}
