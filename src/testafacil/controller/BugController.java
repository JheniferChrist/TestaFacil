package testafacil.controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import testafacil.dao.BugDAO;
import testafacil.dao.EventoBugDAO;
import testafacil.model.Bug;
import testafacil.model.CasoTeste;
import testafacil.model.EventoBug;
import testafacil.model.Execucao;
import testafacil.model.Perfil;
import testafacil.model.Prioridade;
import testafacil.model.Projeto;
import testafacil.model.StatusBug;
import testafacil.model.Usuario;

/**
 * Controller dos bugs (tela "Bugs"): RF009, RF010 e regras RN03 a RN07.
 * Cada mudança grava o bug e um item no histórico (evento_bug) na mesma transação.
 */
public class BugController {

    private final BugDAO dao = new BugDAO();
    private final EventoBugDAO eventos = new EventoBugDAO();

    /** RN03 - Abre o bug a partir de uma execução que falhou (chamado pelo TesteController). */
    Bug abrirDaExecucao(Connection con, Execucao execucao) throws SQLException {
        CasoTeste caso = execucao.getCasoTeste();
        Bug bug = new Bug();
        bug.setTitulo("Falha em " + caso.getCodigo() + " - " + caso.getTitulo());
        bug.setDescricao("Esperado: " + caso.getResultadoEsperado()
                + "\nObtido: " + execucao.getObservacao());
        bug.setPrioridade(caso.getPrioridade());
        bug.setProjeto(caso.getProjeto());
        bug.setExecucaoOrigem(execucao);
        bug.setRelator(execucao.getTestador());
        bug.setDataRegistro(execucao.getDataHora());
        dao.inserir(con, bug);
        registrar(con, bug, StatusBug.ABERTO.toString(), caso.getCodigo() + " falhou", execucao.getTestador());
        return bug;
    }

    /**
     * RN06 - Só desenvolvedor ativo pode ser responsável pela correção.
     * Analista de QA e Administrador atribuem para qualquer desenvolvedor;
     * o desenvolvedor só pode assumir o bug para si mesmo.
     */
    public void atribuirResponsavel(Bug bug, Usuario dev, Usuario quem) {
        if (dev == null || !dev.isAtivo() || !dev.temPerfil(Perfil.DESENVOLVEDOR)) {
            throw new IllegalArgumentException("O responsável pelo bug deve ser um desenvolvedor ativo.");
        }
        if (quem.temPerfil(Perfil.DESENVOLVEDOR) && !quem.equals(dev)) {
            throw new IllegalStateException("O desenvolvedor só pode assumir o bug para si mesmo.");
        }
        Banco.transacao(con -> {
            Bug atual = recarregar(con, bug);
            if (atual.getStatus() == StatusBug.RESOLVIDO || atual.getStatus() == StatusBug.FECHADO) {
                throw new IllegalStateException("Bug \"" + atual.getStatus() + "\" não muda de responsável.");
            }
            if (dev.equals(atual.getResponsavel())) {
                return null;
            }
            atual.setResponsavel(dev);
            dao.atualizar(con, atual);
            registrar(con, atual, "Responsável: " + dev.getNome(), quem.equals(dev) ? "assumiu o bug" : "atribuído", quem);
            copiar(atual, bug);
            return null;
        });
    }

    /**
     * RF010 - Atualiza o status seguindo o fluxo da RN05. Só o responsável leva o bug
     * até "Resolvido"; fechar ou reabrir é decisão do QA (RN07), normalmente pelo reteste.
     */
    public void alterarStatus(Bug bug, StatusBug novo, Usuario quem) {
        Banco.transacao(con -> {
            Bug atual = recarregar(con, bug);
            alterarStatus(con, atual, novo, quem, null);
            copiar(atual, bug);
            return null;
        });
    }

    void alterarStatus(Connection con, Bug bug, StatusBug novo, Usuario quem, String detalhe) throws SQLException {
        if (novo == StatusBug.EM_CORRECAO && bug.getResponsavel() == null) {
            throw new IllegalStateException("O BUG-" + bug.getId()
                    + " precisa de um responsável antes de entrar em correção.");
        }
        boolean acaoDoDev = novo == StatusBug.EM_CORRECAO || novo == StatusBug.RESOLVIDO;
        if (acaoDoDev && !quem.equals(bug.getResponsavel())) {
            throw new IllegalStateException("Só o responsável (" + bug.getResponsavel()
                    + ") pode mudar o BUG-" + bug.getId() + " para \"" + novo + "\".");
        }
        if (!acaoDoDev && !quem.temPerfil(Perfil.ANALISTA_QA)) {
            throw new IllegalStateException("Só o Analista de QA pode mudar um bug para \"" + novo + "\".");
        }
        bug.alterarStatus(novo); // RN05: o modelo confere se a transição é permitida
        dao.atualizar(con, bug);
        registrar(con, bug, novo == StatusBug.ABERTO ? "Reaberto" : novo.toString(), detalhe, quem);
    }

    /** RN04 - Reteste falhou: o bug volta para "Aberto" com o novo resultado obtido. */
    void reabrirNoReteste(Connection con, Bug bug, Execucao reteste) throws SQLException {
        bug.setDescricao("Esperado: " + bug.getEsperado() + "\nObtido: " + reteste.getObservacao());
        alterarStatus(con, bug, StatusBug.ABERTO, reteste.getTestador(), "reteste falhou");
    }

    private void registrar(Connection con, Bug bug, String titulo, String detalhe, Usuario quem) throws SQLException {
        eventos.inserir(con, new EventoBug(bug.getId(), titulo, detalhe, quem));
    }

    /** Lê o bug do banco antes de mudar, para validar sobre a situação atual (outra pessoa pode ter mudado). */
    private Bug recarregar(Connection con, Bug bug) throws SQLException {
        Bug atual = dao.buscarPorId(con, bug.getId());
        if (atual == null) {
            throw new IllegalStateException("O BUG-" + bug.getId() + " não foi encontrado.");
        }
        return atual;
    }

    /** Atualiza o objeto que a tela tem em mãos com o que foi gravado. */
    private static void copiar(Bug de, Bug para) {
        para.setStatus(de.getStatus());
        para.setResponsavel(de.getResponsavel());
        para.setDescricao(de.getDescricao());
    }

    // ---------- consultas ----------

    /** Bug resolvido ligado a um caso de teste, aguardando reteste (ou null). */
    public Bug buscarResolvidoDoCaso(CasoTeste caso) {
        return Banco.usar(con -> buscarResolvidoDoCaso(con, caso));
    }

    Bug buscarResolvidoDoCaso(Connection con, CasoTeste caso) throws SQLException {
        return dao.buscarDoCaso(con, caso, StatusBug.RESOLVIDO);
    }

    /** Bug ainda pendente (Aberto ou Em Correção) ligado ao caso de teste (ou null). */
    public Bug buscarPendenteDoCaso(CasoTeste caso) {
        return Banco.usar(con -> buscarPendenteDoCaso(con, caso));
    }

    Bug buscarPendenteDoCaso(Connection con, CasoTeste caso) throws SQLException {
        return dao.buscarDoCaso(con, caso, StatusBug.ABERTO, StatusBug.EM_CORRECAO);
    }

    /** RF009 - Lista de bugs do projeto com filtros (null = sem filtro), ordenada por prioridade. */
    public List<Bug> listar(Projeto projeto, StatusBug status) {
        return listar(projeto, status, null);
    }

    public List<Bug> listar(Projeto projeto, StatusBug status, Prioridade prioridade) {
        return Banco.usar(con -> dao.listar(con, projeto, status, prioridade));
    }

    /**
     * Filtro "pendentes" muda conforme o perfil de quem está usando:
     * Desenvolvedor - bugs atribuídos a ele que ainda não foram fechados;
     * Analista de QA - bugs resolvidos aguardando reteste;
     * Administrador - bugs abertos ainda sem responsável.
     */
    public List<Bug> listarPendentes(Projeto projeto, Usuario usuario) {
        return listar(projeto, null).stream()
                .filter(b -> ehPendentePara(b, usuario))
                .collect(Collectors.toList());
    }

    public static String nomeDosPendentes(Usuario usuario) {
        switch (usuario.getPerfil()) {
            case DESENVOLVEDOR:
                return "Meus pendentes";
            case ANALISTA_QA:
                return "Aguardando reteste";
            default:
                return "Sem responsável";
        }
    }

    private static boolean ehPendentePara(Bug b, Usuario u) {
        switch (u.getPerfil()) {
            case DESENVOLVEDOR:
                return u.equals(b.getResponsavel()) && b.getStatus() != StatusBug.FECHADO;
            case ANALISTA_QA:
                return b.getStatus() == StatusBug.RESOLVIDO;
            default:
                return b.getStatus() == StatusBug.ABERTO && b.getResponsavel() == null;
        }
    }

    /** Bugs ainda não fechados de cada projeto (id do projeto -> quantidade). */
    public Map<Integer, Integer> contarEmAbertoPorProjeto() {
        return Banco.usar(dao::contarEmAbertoPorProjeto);
    }

    /** Histórico do bug em ordem cronológica (linha do tempo da tela Bugs). */
    public List<EventoBug> historico(Bug bug) {
        return Banco.usar(con -> eventos.listarPorBug(con, bug.getId()));
    }
}
