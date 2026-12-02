package testafacil.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import testafacil.model.Usuario;

/**
 * Acesso à tabela "usuario" (login e tela Usuários).
 */
public class UsuarioDAO {

    private static final String SELECT = "SELECT " + Mapeamento.colunasUsuario("u") + " FROM usuario u ";

    public void inserir(Connection con, Usuario u) throws SQLException {
        String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setBoolean(5, u.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getInt(1));
                }
            }
        }
    }

    public void atualizar(Connection con, Usuario u) throws SQLException {
        String sql = "UPDATE usuario SET nome = ?, email = ?, senha_hash = ?, perfil = ?, ativo = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setBoolean(5, u.isAtivo());
            ps.setInt(6, u.getId());
            ps.executeUpdate();
        }
    }

    /** Usado no login e na validação de e-mail único (RN09). Retorna null se não existir. */
    public Usuario buscarPorEmail(Connection con, String email) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE u.email = ?")) {
            ps.setString(1, email);
            return primeiro(ps);
        }
    }

    public Usuario buscarPorId(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE u.id = ?")) {
            ps.setInt(1, id);
            return primeiro(ps);
        }
    }

    /** Todos os usuários em ordem alfabética. */
    public List<Usuario> listar(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY u.nome")) {
            return lista(ps);
        }
    }

    /** Desenvolvedores que podem receber bugs (RN06). */
    public List<Usuario> listarDesenvolvedoresAtivos(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                SELECT + "WHERE u.perfil = 'DESENVOLVEDOR' AND u.ativo = TRUE ORDER BY u.nome")) {
            return lista(ps);
        }
    }

    private Usuario primeiro(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Mapeamento.usuario(rs, "u") : null;
        }
    }

    private List<Usuario> lista(PreparedStatement ps) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(Mapeamento.usuario(rs, "u"));
            }
        }
        return lista;
    }
}
