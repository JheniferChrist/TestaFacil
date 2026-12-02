package testafacil.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import testafacil.model.Bug;
import testafacil.model.CasoTeste;
import testafacil.model.Execucao;
import testafacil.model.Prioridade;
import testafacil.model.Projeto;
import testafacil.model.StatusBug;

/**
 * Acesso à tabela "bug" (tela Bugs, Painel e regras de reteste).
 */
public class BugDAO {

    /** Bug com projeto, relator, responsável e a execução de origem (com o caso) já montados. */
    private static final String SELECT = "SELECT " + Mapeamento.colunasBug("b") + ", "
            + Mapeamento.colunasProjeto("p") + ", " + Mapeamento.colunasUsuario("rel") + ", "
            + Mapeamento.colunasUsuario("resp") + ", " + Mapeamento.colunasExecucao("e") + ", "
            + Mapeamento.colunasCaso("c") + ", " + Mapeamento.colunasUsuario("ua") + ", "
            + Mapeamento.colunasUsuario("ut")
            + " FROM bug b"
            + " JOIN projeto p ON p.id = b.projeto_id"
            + " JOIN usuario rel ON rel.id = b.relator_id"
            + " LEFT JOIN usuario resp ON resp.id = b.responsavel_id"
            + " LEFT JOIN execucao e ON e.id = b.execucao_id"
            + " LEFT JOIN caso_teste c ON c.id = e.caso_teste_id"
            + " LEFT JOIN usuario ua ON ua.id = c.autor_id"
            + " LEFT JOIN usuario ut ON ut.id = e.testador_id ";

    /** Prioridade mais alta primeiro; empate pelo número do bug. */
    private static final String ORDEM = " ORDER BY FIELD(b.prioridade, 'ALTA', 'MEDIA', 'BAIXA'), b.id";

    public void inserir(Connection con, Bug b) throws SQLException {
        String sql = "INSERT INTO bug (titulo, descricao, prioridade, status, data_registro, projeto_id, "
                + "execucao_id, relator_id, responsavel_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getTitulo());
            ps.setString(2, b.getDescricao());
            ps.setString(3, b.getPrioridade().name());
            ps.setString(4, b.getStatus().name());
            ps.setTimestamp(5, Timestamp.valueOf(b.getDataRegistro()));
            ps.setInt(6, b.getProjeto().getId());
            Mapeamento.inteiroOuNulo(ps, 7, Mapeamento.idOuNulo(b.getExecucaoOrigem()));
            ps.setInt(8, b.getRelator().getId());
            Mapeamento.inteiroOuNulo(ps, 9, Mapeamento.idOuNulo(b.getResponsavel()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    b.setId(rs.getInt(1));
                }
            }
        }
    }

    /** Grava status, responsável e descrição (o que muda depois que o bug é aberto). */
    public void atualizar(Connection con, Bug b) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE bug SET status = ?, responsavel_id = ?, descricao = ? WHERE id = ?")) {
            ps.setString(1, b.getStatus().name());
            Mapeamento.inteiroOuNulo(ps, 2, Mapeamento.idOuNulo(b.getResponsavel()));
            ps.setString(3, b.getDescricao());
            ps.setInt(4, b.getId());
            ps.executeUpdate();
        }
    }

    public Bug buscarPorId(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE b.id = ?")) {
            ps.setInt(1, id);
            List<Bug> lista = lista(ps);
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    /** RF009 - Bugs do projeto com filtros (status ou prioridade null = sem filtro). */
    public List<Bug> listar(Connection con, Projeto projeto, StatusBug status, Prioridade prioridade) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE b.projeto_id = ?");
        if (status != null) {
            sql.append(" AND b.status = ?");
        }
        if (prioridade != null) {
            sql.append(" AND b.prioridade = ?");
        }
        sql.append(ORDEM);
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setInt(i++, projeto.getId());
            if (status != null) {
                ps.setString(i++, status.name());
            }
            if (prioridade != null) {
                ps.setString(i, prioridade.name());
            }
            return lista(ps);
        }
    }

    /** Bug do caso de teste em um dos status informados (o mais antigo), ou null. Usado no reteste (RN03/RN04). */
    public Bug buscarDoCaso(Connection con, CasoTeste caso, StatusBug... status) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE e.caso_teste_id = ? AND b.status IN (");
        for (int i = 0; i < status.length; i++) {
            sql.append(i == 0 ? "?" : ", ?");
        }
        sql.append(") ORDER BY b.id LIMIT 1");
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setInt(1, caso.getId());
            for (int i = 0; i < status.length; i++) {
                ps.setString(i + 2, status[i].name());
            }
            List<Bug> lista = lista(ps);
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    /** Bugs ainda não fechados de cada projeto (id do projeto -> quantidade). */
    public Map<Integer, Integer> contarEmAbertoPorProjeto(Connection con) throws SQLException {
        Map<Integer, Integer> mapa = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT projeto_id, COUNT(*) FROM bug WHERE status <> 'FECHADO' GROUP BY projeto_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapa.put(rs.getInt(1), rs.getInt(2));
            }
        }
        return mapa;
    }

    private List<Bug> lista(PreparedStatement ps) throws SQLException {
        List<Bug> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Bug b = Mapeamento.bug(rs, "b");
                Projeto projeto = Mapeamento.projeto(rs, "p");
                b.setProjeto(projeto);
                b.setRelator(Mapeamento.usuario(rs, "rel"));
                b.setResponsavel(Mapeamento.usuario(rs, "resp"));
                CasoTeste caso = Mapeamento.caso(rs, "c", projeto, Mapeamento.usuario(rs, "ua"));
                Execucao origem = caso == null ? null : Mapeamento.execucao(rs, "e", caso, Mapeamento.usuario(rs, "ut"));
                b.setExecucaoOrigem(origem);
                lista.add(b);
            }
        }
        return lista;
    }
}
