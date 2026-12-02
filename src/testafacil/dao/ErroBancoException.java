package testafacil.dao;

import java.sql.SQLException;

/**
 * Falha de acesso ao banco (MySQL desligado, banco não criado, queda de conexão...).
 * As telas mostram a mensagem amigável; o detalhe técnico fica na causa.
 */
public class ErroBancoException extends RuntimeException {

    public ErroBancoException(SQLException causa) {
        super(mensagem(causa), causa);
    }

    private static String mensagem(SQLException e) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        if (estado.startsWith("08") || e.getErrorCode() == 0 && e.getMessage().contains("Communications link")) {
            return "Não foi possível conectar ao MySQL. Verifique se o servidor está ligado em localhost:3306.";
        }
        if (e.getErrorCode() == 1049 || e.getErrorCode() == 1045) {
            return "O banco db_testafacil não foi encontrado ou o usuário testafacil não tem acesso. "
                    + "Execute os scripts da pasta banco (01_criar_banco.sql e 02_dados_iniciais.sql).";
        }
        return "Erro ao acessar o banco de dados: " + e.getMessage();
    }
}
