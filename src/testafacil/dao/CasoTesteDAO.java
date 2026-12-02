package testafacil.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import testafacil.model.CasoTeste;
import testafacil.model.Projeto;

/**
 * Acesso à tabela "caso_teste" (telas Casos de Teste e Executar Teste).
 */
public class CasoTesteDAO {

    /** Caso com o projeto e o autor já montados. */
    static final String SELECT = "SELECT " + Mapeamento.colunasCaso("c") + ", " + Mapeamento.colunasProjeto("p")
            + ", " + Mapeamento.colunasUsuario("ua")
            + " FROM caso_teste c JOIN projeto p ON p.id = c.projeto_id JOIN usuario ua ON ua.id = c.autor_id ";

    public void inserir(Connection con, CasoTeste c) throws SQLException {
        String sql = "INSERT INTO caso_teste (codigo, titulo, pre_condicao, passos, resultado_esperado, "
                + "prioridade, projeto_id, autor_id, ativo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getTitulo());
            ps.setString(3, c.getPreCondicao());
            ps.setString(4, c.getPassos());
            ps.setString(5, c.getResultadoEsperado());
            ps.setString(6, c.getPrioridade().name());
            ps.setInt(7, c.getProjeto().getId());
            ps.setInt(8, c.getAutor().getId());
            ps.setBoolean(9, c.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setId(rs.getInt(1));
                }
            }
        }
    }

    /** O código, o projeto e o autor não mudam depois de criado. */
    public void atualizar(Connection con, CasoTeste c) throws SQLException {
        String sql = "UPDATE caso_teste SET titulo = ?, pre_condicao = ?, passos = ?, resultado_esperado = ?, "
                + "prioridade = ?, ativo = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getTitulo());
            ps.setString(2, c.getPreCondicao());
            ps.setString(3, c.getPassos());
            ps.setString(4, c.getResultadoEsperado());
            ps.setString(5, c.getPrioridade().name());
            ps.setBoolean(6, c.isAtivo());
            ps.setInt(7, c.getId());
            ps.executeUpdate();
        }
    }

    public CasoTeste buscarPorId(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE c.id = ?")) {
            ps.setInt(1, id);
            List<CasoTeste> lista = lista(ps);
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    /** RF006 - Casos do projeto em ordem de código (somenteAtivos = fila de execução). */
    public List<CasoTeste> listarPorProjeto(Connection con, Projeto projeto, boolean somenteAtivos) throws SQLException {
        String sql = SELECT + "WHERE c.projeto_id = ?" + (somenteAtivos ? " AND c.ativo = TRUE" : "") + " ORDER BY c.codigo";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projeto.getId());
            return lista(ps);
        }
    }

    /** RN01 - Próximo número da sequência do projeto (maior código + 1). */
    public String proximoCodigo(Connection con, Projeto projeto) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 4) AS UNSIGNED)), 0) + 1 FROM caso_teste WHERE projeto_id = ?")) {
            ps.setInt(1, projeto.getId());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return String.format("CT-%03d", rs.getInt(1));
            }
        }
    }

    private List<CasoTeste> lista(PreparedStatement ps) throws SQLException {
        List<CasoTeste> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(Mapeamento.caso(rs, "c", Mapeamento.projeto(rs, "p"), Mapeamento.usuario(rs, "ua")));
            }
        }
        return lista;
    }
}
