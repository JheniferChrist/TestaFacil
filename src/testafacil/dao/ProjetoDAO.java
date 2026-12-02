package testafacil.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import testafacil.model.Projeto;

/**
 * Acesso à tabela "projeto" (tela Projetos e seletor de projeto das outras telas).
 */
public class ProjetoDAO {

    private static final String SELECT = "SELECT " + Mapeamento.colunasProjeto("p") + " FROM projeto p ";

    public void inserir(Connection con, Projeto p) throws SQLException {
        String sql = "INSERT INTO projeto (nome, descricao, ativo) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setBoolean(3, p.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    public void atualizar(Connection con, Projeto p) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE projeto SET nome = ?, descricao = ?, ativo = ? WHERE id = ?")) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setBoolean(3, p.isAtivo());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    /** Busca pelo nome sem diferenciar maiúsculas (a collation do banco ignora maiúsculas e acentos). */
    public Projeto buscarPorNome(Connection con, String nome) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE p.nome = ?")) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Mapeamento.projeto(rs, "p") : null;
            }
        }
    }

    /**
     * RF004 - Lista em ordem alfabética.
     * @param ativo true = só ativos, false = só inativos, null = todos
     * @param busca parte do nome (null ou vazio = sem filtro)
     */
    public List<Projeto> listar(Connection con, Boolean ativo, String busca) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1");
        if (ativo != null) {
            sql.append(" AND p.ativo = ?");
        }
        if (busca != null && !busca.isBlank()) {
            sql.append(" AND p.nome LIKE ?");
        }
        sql.append(" ORDER BY p.nome");
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            if (ativo != null) {
                ps.setBoolean(i++, ativo);
            }
            if (busca != null && !busca.isBlank()) {
                ps.setString(i, "%" + busca.trim() + "%");
            }
            List<Projeto> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(Mapeamento.projeto(rs, "p"));
                }
            }
            return lista;
        }
    }

    /** Quantos casos de teste cada projeto tem (id do projeto -> quantidade). */
    public Map<Integer, Integer> contarCasosPorProjeto(Connection con) throws SQLException {
        Map<Integer, Integer> mapa = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT projeto_id, COUNT(*) FROM caso_teste GROUP BY projeto_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapa.put(rs.getInt(1), rs.getInt(2));
            }
        }
        return mapa;
    }
}
