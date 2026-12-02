package testafacil.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import testafacil.model.CasoTeste;
import testafacil.model.Execucao;
import testafacil.model.Projeto;
import testafacil.model.ResultadoExecucao;

/**
 * Acesso à tabela "execucao" e à view "vw_ultima_execucao" (Executar Teste, Painel, listas).
 */
public class ExecucaoDAO {

    /** Execução com o caso (e seu projeto e autor) e o testador já montados. */
    private static final String SELECT = "SELECT " + Mapeamento.colunasExecucao("e") + ", "
            + Mapeamento.colunasCaso("c") + ", " + Mapeamento.colunasProjeto("p") + ", "
            + Mapeamento.colunasUsuario("ua") + ", " + Mapeamento.colunasUsuario("ut")
            + " FROM execucao e JOIN caso_teste c ON c.id = e.caso_teste_id JOIN projeto p ON p.id = c.projeto_id"
            + " JOIN usuario ua ON ua.id = c.autor_id JOIN usuario ut ON ut.id = e.testador_id ";

    public void inserir(Connection con, Execucao e) throws SQLException {
        String sql = "INSERT INTO execucao (caso_teste_id, testador_id, resultado, observacao, data_hora, bug_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getCasoTeste().getId());
            ps.setInt(2, e.getTestador().getId());
            ps.setString(3, e.getResultado().name());
            ps.setString(4, e.getObservacao());
            ps.setTimestamp(5, Timestamp.valueOf(e.getDataHora()));
            Mapeamento.inteiroOuNulo(ps, 6, Mapeamento.idOuNulo(e.getBugGerado()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                }
            }
        }
    }

    /** Liga a execução ao bug (a execução é gravada antes do bug que ela abre). */
    public void ligarBug(Connection con, int execucaoId, int bugId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE execucao SET bug_id = ? WHERE id = ?")) {
            ps.setInt(1, bugId);
            ps.setInt(2, execucaoId);
            ps.executeUpdate();
        }
    }

    /** RF008 - Histórico de um caso, da mais recente para a mais antiga. */
    public List<Execucao> listarPorCaso(Connection con, CasoTeste caso) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                SELECT + "WHERE e.caso_teste_id = ? ORDER BY e.data_hora DESC, e.id DESC")) {
            ps.setInt(1, caso.getId());
            return lista(ps);
        }
    }

    /** Últimas execuções do projeto (Painel). */
    public List<Execucao> listarUltimasDoProjeto(Connection con, Projeto projeto, int limite) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                SELECT + "WHERE c.projeto_id = ? ORDER BY e.data_hora DESC, e.id DESC LIMIT ?")) {
            ps.setInt(1, projeto.getId());
            ps.setInt(2, limite);
            return lista(ps);
        }
    }

    /** Resultado da última execução de cada caso do projeto (id do caso -> resultado). */
    public Map<Integer, ResultadoExecucao> ultimosResultados(Connection con, Projeto projeto) throws SQLException {
        Map<Integer, ResultadoExecucao> mapa = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT v.caso_teste_id, v.resultado FROM vw_ultima_execucao v "
                + "JOIN caso_teste c ON c.id = v.caso_teste_id WHERE c.projeto_id = ?")) {
            ps.setInt(1, projeto.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mapa.put(rs.getInt(1), ResultadoExecucao.valueOf(rs.getString(2)));
                }
            }
        }
        return mapa;
    }

    /** RF011 - Quantos casos ativos do projeto estão em cada resultado (pela última execução). */
    public Map<ResultadoExecucao, Integer> resumo(Connection con, Projeto projeto) throws SQLException {
        Map<ResultadoExecucao, Integer> mapa = new EnumMap<>(ResultadoExecucao.class);
        for (ResultadoExecucao r : ResultadoExecucao.values()) {
            mapa.put(r, 0);
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT v.resultado, COUNT(*) FROM vw_ultima_execucao v JOIN caso_teste c ON c.id = v.caso_teste_id "
                + "WHERE c.projeto_id = ? AND c.ativo = TRUE GROUP BY v.resultado")) {
            ps.setInt(1, projeto.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mapa.put(ResultadoExecucao.valueOf(rs.getString(1)), rs.getInt(2));
                }
            }
        }
        return mapa;
    }

    private List<Execucao> lista(PreparedStatement ps) throws SQLException {
        List<Execucao> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CasoTeste caso = Mapeamento.caso(rs, "c", Mapeamento.projeto(rs, "p"), Mapeamento.usuario(rs, "ua"));
                lista.add(Mapeamento.execucao(rs, "e", caso, Mapeamento.usuario(rs, "ut")));
            }
        }
        return lista;
    }
}
