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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import testafacil.controller.ValidacaoException;
import testafacil.model.Perfil;
import testafacil.model.Usuario;
import testafacil.view.componentes.Aviso;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Campos;
import testafacil.view.componentes.Cartao;
import testafacil.view.componentes.Icone;
import testafacil.view.componentes.ModeloTabela;
import testafacil.view.componentes.Tabelas;
import testafacil.view.componentes.Tema;
import testafacil.view.componentes.TextoQuebrado;

/**
 * Usuários (RF002, só Administrador): lista e formulário de cadastro/edição.
 * RN08: usuário com registros é inativado, não excluído. RN09: e-mail único e senha com 6+ caracteres.
 */
public class TelaUsuarios extends Tela {

    private static final Map<String, String> NOMES = Map.of("nome", "Nome completo", "email", "E-mail",
            "perfil", "Perfil", "senha", "Senha", "confirmacao", "Confirmar senha");

    private final ModeloTabela<Usuario> modelo;
    private final JTable tabela;
    private final JLabel contagem = Tema.ajuda(" ");

    private final JLabel tituloForm = Tema.secao(" ");
    private final Aviso aviso = new Aviso(Aviso.Tipo.ERRO);
    private final Campos.CampoTexto nome = Campos.texto("Ex.: Bruna Costa");
    private final Campos.CampoTexto email = Campos.texto("nome@empresa.com");
    private final JComboBox<Perfil> perfil = Campos.combo(List.of(Perfil.values()));
    private final Campos.CampoSenha senha = Campos.senha();
    private final Campos.CampoSenha confirmacao = Campos.senha();
    private final JLabel erroNome = Campos.mensagemErro();
    private final JLabel erroEmail = Campos.mensagemErro();
    private final JLabel erroSenha = Campos.mensagemErro();
    private final JLabel erroConfirmacao = Campos.mensagemErro();
    private final JLabel dicaSenha = Tema.ajuda(" ");
    private final JLabel rotuloSenha = new JLabel();
    private final JLabel rotuloConfirmacao = new JLabel();
    private final Botao inativar = new Botao("Inativar", Botao.Estilo.PERIGO);

    private Usuario emEdicao;   // null = novo usuário
    private boolean carregando;
    private boolean modoNovo;

    public TelaUsuarios(JanelaPrincipal janela) {
        super(janela, "Usuários", "Quem acessa o sistema e com qual perfil");
        Botao novo = new Botao("Novo usuário", "Ctrl+N", Botao.Estilo.PRIMARIO).comIcone(Icone.Tipo.MAIS);
        novo.addActionListener(e -> novo());
        acoesTopo.add(novo);

        modelo = new ModeloTabela<>(new String[]{"Nome", "E-mail", "Perfil", "Situação"},
                Usuario::getNome, Usuario::getEmail, u -> u.getPerfil().toString(), Usuario::isAtivo);
        tabela = Tabelas.criar(modelo);
        Tabelas.larguras(tabela, 150, 210, 130, 120);
        Tabelas.linhasApagadas(tabela, linha -> !modelo.getLinha(linha).isAtivo());
        tabela.getAccessibleContext().setAccessibleName("Lista de usuários");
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
        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(Tabelas.emCartao(tabela, contagem,
                Tema.ajuda("Usuários com registros são inativados, não excluídos")), BorderLayout.CENTER);
        corpo.add(esquerda, BorderLayout.CENTER);
        corpo.add(criarFormulario(), BorderLayout.EAST);
    }

    private JPanel criarFormulario() {
        Cartao c = new Cartao(new GridBagLayout(), 22);
        c.setPreferredSize(new Dimension(400, 100));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridwidth = 2;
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

        y = campo(c, g, y, Campos.rotulo("Nome completo", true, nome), nome, erroNome);
        y = campo(c, g, y, Campos.rotulo("E-mail", true, email), email, erroEmail);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 6, 0);
        c.add(Campos.rotulo("Perfil", true, perfil), g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 6, 0);
        c.add(perfil, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        TextoQuebrado ajudaPerfil = new TextoQuebrado(13, false, Tema.TEXTO_2);
        ajudaPerfil.setTexto("QA: escreve e executa testes · Desenvolvedor: corrige bugs · "
                + "Administrador: configura o sistema");
        c.add(ajudaPerfil, g);

        // senha e confirmação lado a lado
        rotuloSenha.setFont(Tema.negrito(14));
        rotuloConfirmacao.setFont(Tema.negrito(14));
        rotuloSenha.setLabelFor(senha);
        rotuloConfirmacao.setLabelFor(confirmacao);
        g.gridwidth = 1;
        g.gridy = y++;
        g.gridx = 0;
        g.insets = new Insets(0, 0, 6, 12);
        c.add(rotuloSenha, g);
        g.gridx = 1;
        g.insets = new Insets(0, 0, 6, 0);
        c.add(rotuloConfirmacao, g);
        g.gridy = y++;
        g.gridx = 0;
        g.insets = new Insets(0, 0, 4, 12);
        c.add(senha, g);
        g.gridx = 1;
        g.insets = new Insets(0, 0, 4, 0);
        c.add(confirmacao, g);
        g.gridy = y++;
        g.gridx = 0;
        g.insets = new Insets(0, 0, 0, 12);
        c.add(erroSenha, g);
        g.gridx = 1;
        g.insets = new Insets(0, 0, 0, 0);
        c.add(erroConfirmacao, g);
        g.gridy = y++;
        g.gridx = 0;
        g.gridwidth = 2;
        g.insets = new Insets(4, 0, 18, 0);
        c.add(dicaSenha, g);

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

    private int campo(JPanel c, GridBagConstraints g, int y, JLabel rotulo, Component campo, JLabel erro) {
        g.gridy = y++;
        g.insets = new Insets(0, 0, 6, 0);
        c.add(rotulo, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 4, 0);
        c.add(campo, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 10, 0);
        c.add(erro, g);
        return y;
    }

    // ---------- lista ----------

    @Override
    public void atualizar() {
        List<Usuario> lista = dados().usuarios().listar();
        carregando = true;
        modelo.setLinhas(lista);
        carregando = false;
        long ativos = lista.stream().filter(Usuario::isAtivo).count();
        contagem.setText(lista.size() + " usuários · " + ativos + " ativos");
        if (modoNovo) {
            return;
        }
        int i = modelo.indiceDe(emEdicao);
        if (i < 0 && !lista.isEmpty()) {
            i = 0;
        }
        if (i >= 0) {
            tabela.setRowSelectionInterval(i, i);
            editar(modelo.getLinha(i));
        }
    }

    // ---------- formulário ----------

    private void editar(Usuario u) {
        emEdicao = u;
        modoNovo = false;
        limparErros();
        tituloForm.setText("Editar usuário");
        nome.setText(u.getNome());
        email.setText(u.getEmail());
        perfil.setSelectedItem(u.getPerfil());
        senha.setText("");
        confirmacao.setText("");
        rotulosSenha(false);
        inativar.setVisible(!u.equals(usuario()));
        inativar.setText(u.isAtivo() ? "Inativar" : "Reativar");
    }

    private void novo() {
        emEdicao = null;
        modoNovo = true;
        limparErros();
        tabela.clearSelection();
        tituloForm.setText("Novo usuário");
        nome.setText("");
        email.setText("");
        perfil.setSelectedItem(Perfil.ANALISTA_QA);
        senha.setText("");
        confirmacao.setText("");
        rotulosSenha(true);
        inativar.setVisible(false);
        nome.requestFocusInWindow();
    }

    private void rotulosSenha(boolean obrigatoria) {
        String asterisco = obrigatoria ? " <font color='" + Tema.hex(Tema.FALHOU) + "'>*</font>" : "";
        rotuloSenha.setText("<html>" + (obrigatoria ? "Senha" : "Nova senha") + asterisco + "</html>");
        rotuloConfirmacao.setText("<html>Confirmar senha" + asterisco + "</html>");
        dicaSenha.setText(obrigatoria ? "Mínimo 6 caracteres"
                : "Deixe em branco para manter a senha atual (mínimo 6 caracteres)");
    }

    private void cancelar() {
        if (emEdicao != null) {
            editar(emEdicao);
        } else {
            modoNovo = false;
            atualizar();
        }
    }

    private void salvar() {
        limparErros();
        String s = new String(senha.getPassword());
        String c = new String(confirmacao.getPassword());
        try {
            if (emEdicao == null) {
                emEdicao = dados().usuarios().cadastrar(nome.getText(), email.getText(),
                        (Perfil) perfil.getSelectedItem(), s, c, usuario());
                janela.toast(true, "Usuário criado.", "<b>" + Tema.html(emEdicao.getNome())
                        + "</b> já pode entrar com o e-mail " + Tema.html(emEdicao.getEmail()) + ".", null, null);
            } else {
                dados().usuarios().atualizar(emEdicao, nome.getText(), email.getText(),
                        (Perfil) perfil.getSelectedItem(), s, c, usuario());
                janela.toast(true, "Alterações salvas.", "Usuário <b>" + Tema.html(emEdicao.getNome())
                        + "</b> atualizado.", null, null);
            }
            modoNovo = false;
            atualizar();
        } catch (ValidacaoException ex) {
            Map<String, String> erros = ex.getErros();
            Campos.erro(nome, erroNome, erros.get("nome"));
            Campos.erro(email, erroEmail, erros.get("email"));
            Campos.erro(senha, erroSenha, erros.get("senha"));
            Campos.erro(confirmacao, erroConfirmacao, erros.get("confirmacao"));
            aviso.setTexto(resumoErros(erros, NOMES));
            aviso.setVisible(true);
            String primeiro = erros.keySet().iterator().next();
            ("nome".equals(primeiro) ? nome : "email".equals(primeiro) ? email
                    : "senha".equals(primeiro) ? senha : confirmacao).requestFocusInWindow();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            avisarErro(ex.getMessage());
        }
    }

    private void alternarSituacao() {
        if (emEdicao == null) {
            return;
        }
        boolean ativar = !emEdicao.isAtivo();
        if (!ativar && !confirmar("Inativar usuário", "Inativar " + emEdicao.getNome() + "?\n"
                + "A pessoa não consegue mais entrar no sistema, mas o histórico dela continua guardado.",
                "Inativar")) {
            return;
        }
        try {
            dados().usuarios().alterarAtivo(emEdicao, ativar, usuario());
            janela.toast(true, ativar ? "Usuário reativado." : "Usuário inativado.",
                    "<b>" + Tema.html(emEdicao.getNome()) + "</b> "
                    + (ativar ? "pode entrar de novo." : "não consegue mais entrar."), null, null);
            atualizar();
        } catch (IllegalStateException ex) {
            avisarErro(ex.getMessage());
        }
    }

    private void limparErros() {
        Campos.erro(nome, erroNome, null);
        Campos.erro(email, erroEmail, null);
        Campos.erro(senha, erroSenha, null);
        Campos.erro(confirmacao, erroConfirmacao, null);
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
