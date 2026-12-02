package testafacil.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import testafacil.controller.Controladores;
import testafacil.controller.ValidacaoException;
import testafacil.dao.ErroBancoException;
import testafacil.model.Usuario;
import testafacil.view.componentes.Aviso;
import testafacil.view.componentes.Botao;
import testafacil.view.componentes.Campos;
import testafacil.view.componentes.Cartao;
import testafacil.view.componentes.Tema;

/**
 * Tela de login (RF001). Entrar com Enter; Alt+M mostra a senha.
 * Confere e-mail e senha (hash SHA-256) na tabela usuario do MySQL.
 */
public class TelaLogin extends JFrame {

    private final Campos.CampoTexto email = Campos.texto("seu.email@empresa.com");
    private final Campos.CampoSenha senha = Campos.senha();
    private final JLabel erroEmail = Campos.mensagemErro();
    private final JLabel erroSenha = Campos.mensagemErro();
    private final Aviso aviso = new Aviso(Aviso.Tipo.ERRO);
    private final char ecoSenha;

    public TelaLogin() {
        super("TestaFácil — Entrar");
        setIconImage(Tema.iconeApp());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(800, 640));
        setLocationRelativeTo(null);
        ecoSenha = senha.getEchoChar();

        JPanel fundo = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(0x163A6B), getWidth(), getHeight(), new Color(0x2B65A8)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        fundo.add(criarCartao());
        setContentPane(fundo);
        SwingUtilities.invokeLater(email::requestFocusInWindow);
    }

    private JPanel criarCartao() {
        Cartao c = new Cartao(new GridBagLayout(), 40);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JLabel titulo = Tema.rotulo("TestaFácil", 30, true, Tema.PRIMARIA_ESCURA);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        g.insets = new Insets(0, 0, 4, 0);
        c.add(titulo, g);
        JLabel sub = Tema.rotulo("Gestão de casos de teste e bugs", 15, false, Tema.TEXTO_2);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        g.insets = new Insets(0, 0, 18, 0);
        c.add(sub, g);

        aviso.setVisible(false);
        g.insets = new Insets(0, 0, 14, 0);
        c.add(aviso, g);

        JLabel rEmail = Campos.rotulo("E-mail", true, email);
        rEmail.setDisplayedMnemonic('E');
        g.insets = new Insets(0, 0, 6, 0);
        c.add(rEmail, g);
        c.add(email, g);
        g.insets = new Insets(0, 0, 10, 0);
        c.add(erroEmail, g);

        JLabel rSenha = Campos.rotulo("Senha", true, senha);
        rSenha.setDisplayedMnemonic('S');
        g.insets = new Insets(0, 0, 6, 0);
        c.add(rSenha, g);
        c.add(senha, g);
        c.add(erroSenha, g);

        JCheckBox mostrar = new JCheckBox("Mostrar senha (Alt+M)");
        mostrar.setMnemonic(KeyEvent.VK_M);
        mostrar.setOpaque(false);
        mostrar.setFont(Tema.fonte(14));
        mostrar.setForeground(Tema.TEXTO_2);
        mostrar.addActionListener(e -> senha.setEchoChar(mostrar.isSelected() ? (char) 0 : ecoSenha));
        g.insets = new Insets(0, -4, 16, 0);
        c.add(mostrar, g);

        Botao entrar = new Botao("Entrar", "Enter", Botao.Estilo.PRIMARIO);
        entrar.setPreferredSize(new Dimension(380, 48));
        entrar.addActionListener(e -> entrar());
        getRootPane().setDefaultButton(entrar);
        g.insets = new Insets(0, -3, 14, -3);
        c.add(entrar, g);

        JLabel esqueceu = Tema.rotulo("Esqueceu a senha? Fale com o administrador do sistema.", 13, false, Tema.TEXTO_2);
        esqueceu.setHorizontalAlignment(SwingConstants.CENTER);
        g.insets = new Insets(0, 0, 0, 0);
        c.add(esqueceu, g);
        return c;
    }

    private void entrar() {
        Campos.erro(email, erroEmail, null);
        Campos.erro(senha, erroSenha, null);
        aviso.setVisible(false);
        try {
            Usuario u = Controladores.get().usuarios().autenticar(email.getText(), new String(senha.getPassword()));
            dispose();
            new JanelaPrincipal(u).setVisible(true);
        } catch (ErroBancoException ex) {
            aviso.setTexto(Tema.html(ex.getMessage()));
            aviso.setVisible(true);
        } catch (ValidacaoException ex) {
            Campos.erro(email, erroEmail, ex.getErros().get("email"));
            Campos.erro(senha, erroSenha, ex.getErros().get("senha"));
            (ex.getErros().containsKey("email") ? email : senha).requestFocusInWindow();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            aviso.setTexto(Tema.html(ex.getMessage()));
            aviso.setVisible(true);
            Campos.erro(email, null, ex instanceof IllegalArgumentException ? "" : null);
            Campos.erro(senha, null, ex instanceof IllegalArgumentException ? "" : null);
            senha.setText("");
            senha.requestFocusInWindow();
        }
        getContentPane().revalidate();
        repaint();
    }
}
