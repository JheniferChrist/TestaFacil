package testafacil.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import testafacil.controller.ValidacaoException;
import testafacil.controller.Controladores;
import testafacil.model.CasoTeste;
import testafacil.model.Execucao;
import testafacil.model.Perfil;
import testafacil.model.Prioridade;
import testafacil.model.Projeto;
import testafacil.model.ResultadoExecucao;
import testafacil.model.Usuario;
import testafacil.view.componentes.Aviso;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Campos;
import testafacil.view.componentes.Formatos;
import testafacil.view.componentes.Tema;

/**
 * Formulário do caso de teste (RF005/RF006): novo, edição ou só leitura (Desenvolvedor).
 * Ctrl+S salva; Esc fecha (pergunta antes de descartar alterações).
 */
public class DialogoCaso extends JDialog {

    private static final Map<String, String> NOMES = Map.of(
            "titulo", "Título", "passos", "Passos", "esperado", "Resultado esperado",
            "prioridade", "Prioridade", "projeto", "Projeto");

    private final JanelaPrincipal janela;
    private final Usuario usuario;
    private final Projeto projeto;
    private final boolean somenteLeitura;
    private CasoTeste caso;            // null enquanto é um caso novo
    private CasoTeste ultimoCriado;
    private boolean alterado;

    private final Aviso aviso = new Aviso(Aviso.Tipo.ERRO);
    private final Campos.CampoTexto codigo = Campos.texto(null);
    private final JComboBox<Prioridade> prioridade = Campos.combo(List.of(Prioridade.ALTA, Prioridade.MEDIA,
            Prioridade.BAIXA));
    private final Campos.CampoTexto titulo = Campos.texto("Ex.: Finalizar compra com cartão de crédito");
    private final Campos.CampoTexto preCondicao = Campos.texto("Ex.: Usuário logado e com 1 produto no carrinho");
    private final JTextArea passos = Campos.area();
    private final JTextArea esperado = Campos.area();
    private final JScrollPane rolPassos = Campos.rolagem(passos, 4);
    private final JScrollPane rolEsperado = Campos.rolagem(esperado, 3);
    private final JLabel erroTitulo = Campos.mensagemErro();
    private final JLabel erroPassos = Campos.mensagemErro();
    private final JLabel erroEsperado = Campos.mensagemErro();
    private final testafacil.view.componentes.TextoQuebrado historico =
            new testafacil.view.componentes.TextoQuebrado(14, false, Tema.TEXTO);
    private final Botao situacao = new Botao("Inativar", Botao.Estilo.PERIGO);

    /**
     * Abre o formulário e espera ele fechar.
     * @param caso caso existente (edição/leitura) ou null para um caso novo
     * @param projetoNovo projeto do caso novo (ignorado na edição)
     * @return o último caso criado (ou o caso editado)
     */
    public static CasoTeste abrir(JanelaPrincipal janela, CasoTeste caso, Projeto projetoNovo) {
        DialogoCaso d = new DialogoCaso(janela, caso, projetoNovo);
        d.setVisible(true);
        return d.ultimoCriado != null ? d.ultimoCriado : caso;
    }

    private DialogoCaso(JanelaPrincipal janela, CasoTeste caso, Projeto projetoNovo) {
        super(janela, true);
        this.janela = janela;
        this.usuario = janela.getUsuario();
        this.caso = caso;
        this.projeto = caso != null ? caso.getProjeto() : projetoNovo;
        this.somenteLeitura = usuario.temPerfil(Perfil.DESENVOLVEDOR);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cancelar();
            }
        });

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.SUPERFICIE);
        raiz.add(criarTopo(), BorderLayout.NORTH);
        JScrollPane rolagem = new JScrollPane(criarFormulario());
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        raiz.add(rolagem, BorderLayout.CENTER);
        raiz.add(criarRodape(), BorderLayout.SOUTH);
        setContentPane(raiz);
        registrarAtalhos();

        preencher();
        observarAlteracoes();
        setTitle(somenteLeitura ? "Caso de teste" : caso == null ? "Novo caso de teste" : "Editar caso de teste");
        setSize(820, caso == null ? 760 : 820);
        setMinimumSize(new Dimension(640, 520));
        setLocationRelativeTo(janela);
        SwingUtilities.invokeLater(() -> (somenteLeitura ? passos : titulo).requestFocusInWindow());
    }

    private JPanel criarTopo() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(Tema.SUPERFICIE);
        topo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(18, 28, 16, 24)));
        String texto = somenteLeitura ? "Caso de teste " + caso.getCodigo()
                : caso == null ? "Novo caso de teste" : "Editar caso " + caso.getCodigo();
        topo.add(Tema.rotulo(texto, 20, true, Tema.TEXTO), BorderLayout.WEST);
        topo.add(Tema.ajuda("Esc para fechar"), BorderLayout.EAST);
        return topo;
    }

    private JPanel criarFormulario() {
        JPanel f = new testafacil.view.componentes.PainelRolavel(new GridBagLayout());
        f.setBackground(Tema.SUPERFICIE);
        f.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.weightx = 1;
        g.gridx = 0;
        g.gridwidth = 3;
        int y = 0;

        aviso.setVisible(false);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        f.add(aviso, g);

        // linha Projeto | Código | Prioridade
        Campos.CampoTexto campoProjeto = Campos.texto(null);
        campoProjeto.setText(projeto == null ? "" : projeto.getNome());
        campoProjeto.setEditable(false);
        codigo.setEditable(false);
        g.gridwidth = 1;
        g.gridy = y++;
        g.insets = new Insets(0, 0, 6, 16);
        g.gridx = 0;
        f.add(Campos.rotulo("Projeto", false, campoProjeto), g);
        g.gridx = 1;
        f.add(Campos.rotulo("Código", false, codigo), g);
        g.gridx = 2;
        g.insets = new Insets(0, 0, 6, 0);
        f.add(Campos.rotulo("Prioridade", true, prioridade), g);
        g.gridy = y++;
        g.gridx = 0;
        g.insets = new Insets(0, 0, 4, 16);
        f.add(campoProjeto, g);
        g.gridx = 1;
        f.add(codigo, g);
        g.gridx = 2;
        g.insets = new Insets(0, 0, 4, 0);
        f.add(prioridade, g);
        g.gridy = y++;
        g.gridx = 1;
        g.insets = new Insets(0, 0, 12, 16);
        f.add(Tema.ajuda("Gerado automaticamente"), g);

        g.gridx = 0;
        g.gridwidth = 3;
        y = campo(f, g, y, Campos.rotulo("Título", true, titulo), titulo, erroTitulo);
        y = campo(f, g, y, Campos.rotulo("Pré-condição", false, preCondicao), preCondicao, null);
        y = campo(f, g, y, Campos.rotulo("Passos (um por linha)", true, rolPassos), rolPassos, erroPassos);
        y = campo(f, g, y, Campos.rotulo("Resultado esperado", true, rolEsperado), rolEsperado, erroEsperado);

        g.gridy = y++;
        g.insets = new Insets(0, 0, 0, 0);
        if (!somenteLeitura) {
            f.add(Tema.ajuda("* Campos obrigatórios"), g);
        }
        if (caso != null) {
            g.gridy = y++;
            g.insets = new Insets(18, 0, 6, 0);
            f.add(Tema.rotulo("Histórico de execuções", 15, true, Tema.TEXTO), g);
            g.gridy = y++;
            g.insets = new Insets(0, 0, 0, 0);
            f.add(historico, g);
        }
        g.gridy = y;
        g.weighty = 1;
        JPanel sobra = new JPanel();
        sobra.setOpaque(false);
        f.add(sobra, g);
        return f;
    }

    private int campo(JPanel f, GridBagConstraints g, int y, JLabel rotulo, JComponent campo, JLabel erro) {
        g.gridy = y++;
        g.insets = new Insets(0, 0, 6, 0);
        f.add(rotulo, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, erro == null ? 14 : 4, 0);
        f.add(campo, g);
        if (erro != null) {
            g.gridy = y++;
            g.insets = new Insets(0, 0, 10, 0);
            f.add(erro, g);
        }
        return y;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(Tema.CABECALHO_TABELA);
        rodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.setOpaque(false);
        if (somenteLeitura) {
            Botao fechar = new Botao("Fechar", "Esc", Botao.Estilo.PRIMARIO);
            fechar.addActionListener(e -> dispose());
            direita.add(fechar);
            rodape.add(Tema.ajuda("Somente leitura: o Desenvolvedor consulta os casos para reproduzir os bugs."),
                    BorderLayout.WEST);
        } else {
            Botao cancelar = new Botao("Cancelar", "Esc", Botao.Estilo.SECUNDARIO);
            cancelar.addActionListener(e -> cancelar());
            direita.add(cancelar);
            if (caso == null) {
                Botao salvarOutro = new Botao("Salvar e criar outro", Botao.Estilo.SECUNDARIO);
                salvarOutro.addActionListener(e -> salvar(true));
                direita.add(salvarOutro);
            }
            Botao salvar = new Botao("Salvar", "Ctrl+S", Botao.Estilo.PRIMARIO);
            salvar.addActionListener(e -> salvar(false));
            direita.add(salvar);
            if (caso != null) {
                situacao.addActionListener(e -> alternarSituacao());
                JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                esquerda.setOpaque(false);
                esquerda.add(situacao);
                rodape.add(esquerda, BorderLayout.WEST);
            }
        }
        rodape.add(direita, BorderLayout.EAST);
        return rodape;
    }

    private void registrarAtalhos() {
        JComponent raiz = getRootPane();
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fechar");
        raiz.getActionMap().put("fechar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelar();
            }
        });
        if (!somenteLeitura) {
            raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "salvar");
            raiz.getActionMap().put("salvar", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    salvar(false);
                }
            });
        }
    }

    private void preencher() {
        if (caso == null) {
            codigo.setText(Controladores.get().testes().proximoCodigo(projeto));
            prioridade.setSelectedItem(Prioridade.MEDIA);
        } else {
            codigo.setText(caso.getCodigo());
            prioridade.setSelectedItem(caso.getPrioridade());
            titulo.setText(caso.getTitulo());
            preCondicao.setText(caso.getPreCondicao() == null ? "" : caso.getPreCondicao());
            passos.setText(caso.getPassos());
            esperado.setText(caso.getResultadoEsperado());
            passos.setCaretPosition(0);
            esperado.setCaretPosition(0);
            atualizarSituacao();
            preencherHistorico();
        }
        if (somenteLeitura) {
            prioridade.setEnabled(false);
            for (JTextComponent c : new JTextComponent[]{titulo, preCondicao, passos, esperado}) {
                c.setEditable(false);
            }
        }
    }

    private void preencherHistorico() {
        List<Execucao> lista = Controladores.get().testes().listarExecucoes(caso);
        if (lista.isEmpty()) {
            historico.setHtml("<font color='" + Tema.hex(Tema.TEXTO_2) + "'>Este caso ainda não foi executado.</font>");
            return;
        }
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (Execucao e : lista) {
            if (n++ == 6) {
                break;
            }
            ResultadoExecucao r = e.getResultado();
            String cor = Tema.hex(r == ResultadoExecucao.PASSOU ? Tema.PASSOU
                    : r == ResultadoExecucao.FALHOU ? Tema.FALHOU : Tema.BLOQUEADO);
            sb.append("<font color='").append(cor).append("'><b>").append(r).append("</b></font>")
                    .append(" · ").append(Tema.html(e.getTestador().getNome()))
                    .append(" · ").append(Formatos.quando(e.getDataHora()));
            if (e.getObservacao() != null) {
                sb.append("<font color='").append(Tema.hex(Tema.TEXTO_2)).append("'> · ")
                        .append(Tema.html(e.getObservacao())).append("</font>");
            }
            if (e.getBugGerado() != null) {
                sb.append(" · BUG-").append(e.getBugGerado().getId());
            }
            sb.append("<br>");
        }
        historico.setHtml(sb.toString());
    }

    private void atualizarSituacao() {
        boolean ativo = caso.isAtivo();
        situacao.setText(ativo ? "Inativar" : "Reativar");
        situacao.setToolTipText(ativo ? "Caso inativo não aparece na fila de execução (RN08)" : null);
    }

    private void observarAlteracoes() {
        DocumentListener ouvinte = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { alterado = true; }

            @Override
            public void removeUpdate(DocumentEvent e) { alterado = true; }

            @Override
            public void changedUpdate(DocumentEvent e) { alterado = true; }
        };
        for (JTextComponent c : new JTextComponent[]{titulo, preCondicao, passos, esperado}) {
            c.getDocument().addDocumentListener(ouvinte);
        }
        prioridade.addActionListener(e -> alterado = true);
    }

    private void salvar(boolean criarOutro) {
        limparErros();
        try {
            Prioridade p = (Prioridade) prioridade.getSelectedItem();
            if (caso == null) {
                CasoTeste novo = Controladores.get().testes().cadastrarCaso(titulo.getText(), preCondicao.getText(),
                        passos.getText(), esperado.getText(), p, projeto, usuario);
                ultimoCriado = novo;
                if (criarOutro) {
                    prepararProximo(novo);
                    return;
                }
                janela.toast(true, "Caso de teste salvo.", "<b>" + novo.getCodigo() + "</b> foi criado em "
                        + Tema.html(projeto.getNome()) + ".", null, null);
            } else {
                Controladores.get().testes().atualizarCaso(caso, titulo.getText(), preCondicao.getText(),
                        passos.getText(), esperado.getText(), p, usuario);
                janela.toast(true, "Alterações salvas.", "<b>" + caso.getCodigo() + "</b> foi atualizado.",
                        null, null);
            }
            dispose();
        } catch (ValidacaoException ex) {
            mostrarErros(ex.getErros());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            aviso.setTipo(Aviso.Tipo.ERRO);
            aviso.setTexto(Tema.html(ex.getMessage()));
            aviso.setVisible(true);
        }
    }

    /** "Salvar e criar outro": limpa os campos e mantém projeto e prioridade. */
    private void prepararProximo(CasoTeste salvo) {
        aviso.setTipo(Aviso.Tipo.SUCESSO);
        aviso.setTexto("<b>" + salvo.getCodigo() + "</b> salvo. Preencha o próximo caso de teste.");
        aviso.setVisible(true);
        codigo.setText(Controladores.get().testes().proximoCodigo(projeto));
        titulo.setText("");
        preCondicao.setText("");
        passos.setText("");
        esperado.setText("");
        alterado = false;
        titulo.requestFocusInWindow();
    }

    private void mostrarErros(Map<String, String> erros) {
        Campos.erro(titulo, erroTitulo, erros.get("titulo"));
        Campos.erro(rolPassos, erroPassos, erros.get("passos"));
        Campos.erro(rolEsperado, erroEsperado, erros.get("esperado"));
        aviso.setTipo(Aviso.Tipo.ERRO);
        aviso.setTexto(Tela.resumoErros(new LinkedHashMap<>(erros), NOMES));
        aviso.setVisible(true);
        String primeiro = erros.keySet().iterator().next();
        JComponent foco = "titulo".equals(primeiro) ? titulo
                : "passos".equals(primeiro) ? passos : "esperado".equals(primeiro) ? esperado : prioridade;
        foco.requestFocusInWindow();
    }

    private void limparErros() {
        Campos.erro(titulo, erroTitulo, null);
        Campos.erro(rolPassos, erroPassos, null);
        Campos.erro(rolEsperado, erroEsperado, null);
        aviso.setVisible(false);
    }

    private void alternarSituacao() {
        boolean ativar = !caso.isAtivo();
        if (!ativar) {
            Object[] opcoes = {"Inativar", "Cancelar"};
            int r = JOptionPane.showOptionDialog(this, "Inativar " + caso.getCodigo() + "?\n"
                    + "O caso sai da fila de execução, mas o histórico continua guardado.", "Inativar caso",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]);
            if (r != 0) {
                return;
            }
        }
        try {
            Controladores.get().testes().alterarAtivo(caso, ativar, usuario);
            atualizarSituacao();
            janela.toast(true, ativar ? "Caso reativado." : "Caso inativado.",
                    "<b>" + caso.getCodigo() + "</b> " + (ativar ? "voltou para a fila de execução." : "não aparece mais na fila."),
                    null, null);
            dispose();
        } catch (IllegalStateException ex) {
            aviso.setTipo(Aviso.Tipo.ERRO);
            aviso.setTexto(Tema.html(ex.getMessage()));
            aviso.setVisible(true);
        }
    }

    private void cancelar() {
        if (alterado && !somenteLeitura) {
            Object[] opcoes = {"Descartar", "Continuar editando"};
            int r = JOptionPane.showOptionDialog(this, "Descartar as alterações que ainda não foram salvas?",
                    "Descartar alterações", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                    opcoes, opcoes[1]);
            if (r != 0) {
                return;
            }
        }
        dispose();
    }
}
