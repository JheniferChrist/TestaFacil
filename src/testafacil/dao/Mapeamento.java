package testafacil.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import testafacil.model.Bug;
import testafacil.model.CasoTeste;
import testafacil.model.Execucao;
import testafacil.model.Perfil;
import testafacil.model.Prioridade;
import testafacil.model.Projeto;
import testafacil.model.ResultadoExecucao;
import testafacil.model.StatusBug;
import testafacil.model.Usuario;

/**
 * Converte linhas do banco em objetos do modelo.
 *
 * Nas consultas com JOIN, cada tabela recebe um apelido (ex.: "rel" para o relator)
 * e as colunas vêm como rel_id, rel_nome... Assim o mesmo código monta o usuário,
 * seja ele relator, responsável, autor ou testador.
 */
final class Mapeamento {

    private Mapeamento() {
    }

    // ---------- colunas para o SELECT ----------

    static String colunasUsuario(String a) {
        return a + ".id AS " + a + "_id, " + a + ".nome AS " + a + "_nome, " + a + ".email AS " + a + "_email, "
                + a + ".senha_hash AS " + a + "_senha_hash, " + a + ".perfil AS " + a + "_perfil, "
                + a + ".ativo AS " + a + "_ativo";
    }

    static String colunasProjeto(String a) {
        return a + ".id AS " + a + "_id, " + a + ".nome AS " + a + "_nome, " + a + ".descricao AS " + a + "_descricao, "
                + a + ".ativo AS " + a + "_ativo";
    }

    static String colunasCaso(String a) {
        return a + ".id AS " + a + "_id, " + a + ".codigo AS " + a + "_codigo, " + a + ".titulo AS " + a + "_titulo, "
                + a + ".pre_condicao AS " + a + "_pre_condicao, " + a + ".passos AS " + a + "_passos, "
                + a + ".resultado_esperado AS " + a + "_resultado_esperado, " + a + ".prioridade AS " + a + "_prioridade, "
                + a + ".ativo AS " + a + "_ativo";
    }

    static String colunasExecucao(String a) {
        return a + ".id AS " + a + "_id, " + a + ".resultado AS " + a + "_resultado, "
                + a + ".observacao AS " + a + "_observacao, " + a + ".data_hora AS " + a + "_data_hora, "
                + a + ".bug_id AS " + a + "_bug_id";
    }

    static String colunasBug(String a) {
        return a + ".id AS " + a + "_id, " + a + ".titulo AS " + a + "_titulo, " + a + ".descricao AS " + a + "_descricao, "
                + a + ".prioridade AS " + a + "_prioridade, " + a + ".status AS " + a + "_status, "
                + a + ".data_registro AS " + a + "_data_registro";
    }

    // ---------- montagem dos objetos ----------

    /** Retorna null quando o LEFT JOIN não encontrou o usuário. */
    static Usuario usuario(ResultSet rs, String a) throws SQLException {
        int id = rs.getInt(a + "_id");
        if (rs.wasNull()) {
            return null;
        }
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome(rs.getString(a + "_nome"));
        u.setEmail(rs.getString(a + "_email"));
        u.setSenhaHash(rs.getString(a + "_senha_hash"));
        u.setPerfil(Perfil.valueOf(rs.getString(a + "_perfil")));
        u.setAtivo(rs.getBoolean(a + "_ativo"));
        return u;
    }

    static Projeto projeto(ResultSet rs, String a) throws SQLException {
        int id = rs.getInt(a + "_id");
        if (rs.wasNull()) {
            return null;
        }
        Projeto p = new Projeto(id, rs.getString(a + "_nome"), rs.getString(a + "_descricao"));
        p.setAtivo(rs.getBoolean(a + "_ativo"));
        return p;
    }

    static CasoTeste caso(ResultSet rs, String a, Projeto projeto, Usuario autor) throws SQLException {
        int id = rs.getInt(a + "_id");
        if (rs.wasNull()) {
            return null;
        }
        CasoTeste c = new CasoTeste(rs.getString(a + "_titulo"), rs.getString(a + "_pre_condicao"),
                rs.getString(a + "_passos"), rs.getString(a + "_resultado_esperado"),
                Prioridade.valueOf(rs.getString(a + "_prioridade")), projeto, autor);
        c.setId(id);
        c.setCodigo(rs.getString(a + "_codigo"));
        c.setAtivo(rs.getBoolean(a + "_ativo"));
        return c;
    }

    /** O bug ligado vem só com o número (e, se a consulta trouxer, título e status). */
    static Execucao execucao(ResultSet rs, String a, CasoTeste caso, Usuario testador) throws SQLException {
        int id = rs.getInt(a + "_id");
        if (rs.wasNull()) {
            return null;
        }
        Execucao e = new Execucao(caso, testador, ResultadoExecucao.valueOf(rs.getString(a + "_resultado")),
                rs.getString(a + "_observacao"));
        e.setId(id);
        e.setDataHora(dataHora(rs, a + "_data_hora"));
        int bugId = rs.getInt(a + "_bug_id");
        if (!rs.wasNull()) {
            Bug ligado = new Bug();
            ligado.setId(bugId);
            e.setBugGerado(ligado);
        }
        return e;
    }

    static Bug bug(ResultSet rs, String a) throws SQLException {
        Bug b = new Bug();
        b.setId(rs.getInt(a + "_id"));
        b.setTitulo(rs.getString(a + "_titulo"));
        b.setDescricao(rs.getString(a + "_descricao"));
        b.setPrioridade(Prioridade.valueOf(rs.getString(a + "_prioridade")));
        b.setStatus(StatusBug.valueOf(rs.getString(a + "_status")));
        b.setDataRegistro(dataHora(rs, a + "_data_registro"));
        return b;
    }

    // ---------- datas e valores nulos ----------

    static LocalDateTime dataHora(ResultSet rs, String coluna) throws SQLException {
        Timestamp t = rs.getTimestamp(coluna);
        return t == null ? null : t.toLocalDateTime();
    }

    static void inteiroOuNulo(PreparedStatement ps, int posicao, Integer valor) throws SQLException {
        if (valor == null) {
            ps.setNull(posicao, Types.INTEGER);
        } else {
            ps.setInt(posicao, valor);
        }
    }

    static Integer idOuNulo(Object entidade) {
        if (entidade instanceof Usuario) {
            return ((Usuario) entidade).getId();
        }
        if (entidade instanceof Execucao) {
            return ((Execucao) entidade).getId();
        }
        if (entidade instanceof Bug) {
            return ((Bug) entidade).getId();
        }
        return null;
    }
}
