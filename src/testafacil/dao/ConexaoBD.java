package testafacil.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Abre conexões com o banco MySQL "db_testafacil".
 * O banco é criado pelos scripts banco/01_criar_banco.sql e banco/02_dados_iniciais.sql.
 * A aplicação usa o usuário "testafacil", que só pode ler e gravar dados (RNF003).
 */
public final class ConexaoBD {

    private static final String URL = "jdbc:mysql://localhost:3306/db_testafacil"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo"
            + "&characterEncoding=UTF-8";
    private static final String USUARIO = "testafacil";
    private static final String SENHA = "testafacil123";

    private ConexaoBD() {
    }

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
