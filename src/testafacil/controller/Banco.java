package testafacil.controller;

import java.sql.Connection;
import java.sql.SQLException;
import testafacil.dao.ConexaoBD;
import testafacil.dao.ErroBancoException;

/**
 * Abre a conexão para cada operação dos controllers e cuida das transações.
 * Erros de SQL viram ErroBancoException (com mensagem amigável para a tela).
 */
final class Banco {

    /** Operação que usa uma conexão aberta. */
    interface Operacao<T> {
        T executar(Connection con) throws SQLException;
    }

    private Banco() {
    }

    /** Uma operação simples (consulta ou uma única gravação). */
    static <T> T usar(Operacao<T> op) {
        try (Connection con = ConexaoBD.conectar()) {
            return op.executar(con);
        } catch (SQLException e) {
            throw new ErroBancoException(e);
        }
    }

    /**
     * Várias gravações que precisam acontecer juntas (ex.: execução + bug + histórico).
     * Se qualquer passo falhar, inclusive uma regra de negócio, nada é gravado (rollback).
     */
    static <T> T transacao(Operacao<T> op) {
        try (Connection con = ConexaoBD.conectar()) {
            con.setAutoCommit(false);
            try {
                T resultado = op.executar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new ErroBancoException(e);
        }
    }
}
