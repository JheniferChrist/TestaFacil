package testafacil;

import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import testafacil.dao.ConexaoBD;
import testafacil.dao.ErroBancoException;
import testafacil.view.TelaLogin;
import testafacil.view.componentes.Tema;

/**
 * Classe principal do TestaFácil - gestão de casos de teste e bugs.
 *
 * Interface em Swing (pacote view), regras de negócio nos controllers
 * e dados no MySQL, acessados pelos DAOs (banco db_testafacil).
 * Antes de rodar, execute os scripts da pasta "banco" no MySQL Workbench.
 */
public class TestaFacil {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.aplicarPadroes();
            Thread.setDefaultUncaughtExceptionHandler((thread, erro) -> mostrarErro(erro));
            if (bancoDisponivel()) {
                new TelaLogin().setVisible(true);
            } else {
                System.exit(1);
            }
        });
    }

    /** Testa a conexão antes de abrir o login; se falhar, explica o que fazer. */
    private static boolean bancoDisponivel() {
        try (Connection con = ConexaoBD.conectar()) {
            return con.isValid(3);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, new ErroBancoException(e).getMessage()
                    + "\n\nPara preparar o banco, abra o MySQL Workbench e execute, nesta ordem:\n"
                    + "  banco/01_criar_banco.sql\n  banco/02_dados_iniciais.sql",
                    "TestaFácil - banco de dados indisponível", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Erro que nenhuma tela tratou (ex.: o MySQL caiu no meio do uso): avisa sem fechar o programa. */
    private static void mostrarErro(Throwable erro) {
        Throwable causa = erro;
        while (causa.getCause() != null && !(causa instanceof ErroBancoException)) {
            causa = causa.getCause();
        }
        String mensagem = causa instanceof ErroBancoException ? causa.getMessage()
                : "Ocorreu um erro inesperado: " + erro;
        erro.printStackTrace();
        Runnable aviso = () -> JOptionPane.showMessageDialog(null, mensagem, "TestaFácil",
                JOptionPane.ERROR_MESSAGE);
        if (SwingUtilities.isEventDispatchThread()) {
            aviso.run();
        } else {
            SwingUtilities.invokeLater(aviso);
        }
    }
}
