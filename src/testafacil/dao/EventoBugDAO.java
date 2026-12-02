package testafacil.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import testafacil.model.EventoBug;

/**
 * Acesso à tabela "evento_bug" (histórico do bug na tela Bugs).
 */
public class EventoBugDAO {

    public void inserir(Connection con, EventoBug ev) throws SQLException {
        String sql = "INSERT INTO evento_bug (bug_id, titulo, detalhe, usuario_id, data_hora) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ev.getBugId());
            ps.setString(2, ev.getTitulo());
            ps.setString(3, ev.getDetalhe());
            ps.setInt(4, ev.getUsuario().getId());
            ps.setTimestamp(5, Timestamp.valueOf(ev.getDataHora()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    ev.setId(rs.getInt(1));
                }
            }
        }
    }

    /** Histórico do bug em ordem cronológica (o mais antigo primeiro). */
    public List<EventoBug> listarPorBug(Connection con, int bugId) throws SQLException {
        String sql = "SELECT ev.id, ev.bug_id, ev.titulo, ev.detalhe, ev.data_hora, " + Mapeamento.colunasUsuario("u")
                + " FROM evento_bug ev JOIN usuario u ON u.id = ev.usuario_id"
                + " WHERE ev.bug_id = ? ORDER BY ev.data_hora, ev.id";
        List<EventoBug> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bugId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EventoBug ev = new EventoBug(rs.getInt("bug_id"), rs.getString("titulo"), rs.getString("detalhe"),
                            Mapeamento.usuario(rs, "u"));
                    ev.setId(rs.getInt("id"));
                    ev.setDataHora(Mapeamento.dataHora(rs, "data_hora"));
                    lista.add(ev);
                }
            }
        }
        return lista;
    }
}
