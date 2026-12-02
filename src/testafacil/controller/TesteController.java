package testafacil.controller;

import java.util.List;
import java.util.Map;
import testafacil.dao.CasoTesteDAO;
import testafacil.dao.ExecucaoDAO;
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
 * Controller das telas "Casos de Teste", "Executar Teste" e "Painel".
 * Valida as regras RN01, RN02, RN03, RN04 e RN08 e grava no MySQL pelos DAOs.
 */
public class TesteController {

    private final CasoTesteDAO casoDao = new CasoTesteDAO();
    private final ExecucaoDAO execucaoDao = new ExecucaoDAO();
    private final BugController bugController;

    public TesteController(BugController bugController) {
        this.bugController = bugController;
    }

    /** RF005 - Cadastro de caso de teste. O código é gerado na mesma transação (RN01). */
    public CasoTeste cadastrarCaso(String titulo, String preCondicao, String passos, String esperado,
                                   Prioridade prioridade, Projeto projeto, Usuario autor) {
        exigirQaOuAdmin(autor);
        validarCaso(titulo, passos, esperado, prioridade);
        new ValidacaoException.Coletor()
                .exigir(projeto != null && projeto.isAtivo(), "projeto", "Selecione um projeto ativo.")
                .lancarSeHouver();
        CasoTeste caso = new CasoTeste(titulo.trim(), limpar(preCondicao), passos.trim(), esperado.trim(),
                prioridade, projeto, autor);
        return Banco.transacao(con -> {
            caso.setCodigo(casoDao.proximoCodigo(con, projeto));
            casoDao.inserir(con, caso);
            return caso;
        });
    }

    /** RF006 - Edição de caso de teste. O código e o projeto não mudam. */
    public void atualizarCaso(CasoTeste caso, String titulo, String preCondicao, String passos, String esperado,
                              Prioridade prioridade, Usuario quem) {
        exigirQaOuAdmin(quem);
        validarCaso(titulo, passos, esperado, prioridade);
        caso.setTitulo(titulo.trim());
        caso.setPreCondicao(limpar(preCondicao));
        caso.setPassos(passos.trim());
        caso.setResultadoEsperado(esperado.trim());
        caso.setPrioridade(prioridade);
        Banco.usar(con -> {
            casoDao.atualizar(con, caso);
            return null;
        });
    }

    /** RN08 - Caso com histórico não é excluído: é inativado (e pode ser reativado). */
    public void alterarAtivo(CasoTeste caso, boolean ativo, Usuario quem) {
        exigirQaOuAdmin(quem);
        if (ativo && !caso.getProjeto().isAtivo()) {
            throw new IllegalStateException("O projeto " + caso.getProjeto() + " está inativo; reative o projeto antes.");
        }
        caso.setAtivo(ativo);
        Banco.usar(con -> {
            casoDao.atualizar(con, caso);
            return null;
        });
    }

    private void validarCaso(String titulo, String passos, String esperado, Prioridade prioridade) {
        new ValidacaoException.Coletor()
                .exigir(!ValidacaoException.vazio(titulo), "titulo", "Informe o título do caso de teste.")
                .exigir(titulo == null || titulo.trim().length() <= 120, "titulo", "O título pode ter até 120 caracteres.")
                .exigir(!ValidacaoException.vazio(passos), "passos", "Descreva pelo menos um passo do teste.")
                .exigir(!ValidacaoException.vazio(esperado), "esperado", "Informe o resultado esperado.")
                .exigir(prioridade != null, "prioridade", "Escolha a prioridade.")
                .lancarSeHouver();
    }

    private void exigirQaOuAdmin(Usuario quem) {
        if (!quem.temPerfil(Perfil.ANALISTA_QA) && !quem.temPerfil(Perfil.ADMINISTRADOR)) {
            throw new IllegalStateException("Só Analista de QA ou Administrador cadastram e editam casos de teste.");
        }
    }

    private static String limpar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    /** RN01 - Próximo código do projeto (mostrado no formulário de caso novo). */
    public String proximoCodigo(Projeto projeto) {
        return Banco.usar(con -> casoDao.proximoCodigo(con, projeto));
    }

    /**
     * RF007 - Registra a execução de um caso de teste, tudo em uma transação:
     * RN02: caso e projeto ativos; falha e bloqueio exigem observação.
     * RN03: falha abre bug automaticamente (sem duplicar bug ainda pendente).
     * RN04: se o caso tinha bug "Resolvido" aguardando reteste,
     *       passou = bug fechado; falhou = bug reaberto (sem abrir outro).
     */
    public Execucao executar(CasoTeste caso, Usuario testador, ResultadoExecucao resultado, String observacao) {
        if (!testador.temPerfil(Perfil.ANALISTA_QA)) {
            throw new IllegalStateException("Só Analista de QA registra execução de teste.");
        }
        if (!caso.getProjeto().isAtivo()) {
            throw new IllegalStateException("O projeto " + caso.getProjeto() + " está inativo; seus casos não podem ser executados.");
        }
        if (!caso.isAtivo()) {
            throw new IllegalStateException("O caso " + caso.getCodigo() + " está inativo e não pode ser executado.");
        }
        if (resultado == null) {
            throw new ValidacaoException(Map.of("resultado", "Escolha o resultado: Passou, Falhou ou Bloqueado."));
        }
        if (resultado != ResultadoExecucao.PASSOU && ValidacaoException.vazio(observacao)) {
            throw new ValidacaoException(Map.of("observacao",
                    "Descreva o que aconteceu: a observação é obrigatória para \"" + resultado + "\"."));
        }

        return Banco.transacao(con -> {
            Execucao exec = new Execucao(caso, testador, resultado, limpar(observacao));
            execucaoDao.inserir(con, exec);

            Bug aguardandoReteste = bugController.buscarResolvidoDoCaso(con, caso);
            Bug pendente = bugController.buscarPendenteDoCaso(con, caso);
            Bug ligado = null;
            if (aguardandoReteste != null && resultado == ResultadoExecucao.PASSOU) {
                bugController.alterarStatus(con, aguardandoReteste, StatusBug.FECHADO, testador, "reteste passou");
                ligado = aguardandoReteste;
            } else if (aguardandoReteste != null && resultado == ResultadoExecucao.FALHOU) {
                bugController.reabrirNoReteste(con, aguardandoReteste, exec);
                ligado = aguardandoReteste;
            } else if (pendente != null && resultado == ResultadoExecucao.FALHOU) {
                ligado = pendente;   // RN03: não duplica bug que ainda está em aberto
            } else if (resultado == ResultadoExecucao.FALHOU) {
                ligado = bugController.abrirDaExecucao(con, exec);
            }
            if (ligado != null) {
                execucaoDao.ligarBug(con, exec.getId(), ligado.getId());
                exec.setBugGerado(ligado);
            }
            return exec;
        });
    }

    /** Resultado da última execução de cada caso do projeto (id do caso -> resultado; ausente = não executado). */
    public Map<Integer, ResultadoExecucao> ultimosResultados(Projeto projeto) {
        return Banco.usar(con -> execucaoDao.ultimosResultados(con, projeto));
    }

    /** RF006 - Casos de um projeto (ativos e inativos). */
    public List<CasoTeste> listarCasos(Projeto projeto) {
        return Banco.usar(con -> casoDao.listarPorProjeto(con, projeto, false));
    }

    /** Casos ativos de um projeto (fila da tela Executar Teste). */
    public List<CasoTeste> listarCasosAtivos(Projeto projeto) {
        return Banco.usar(con -> casoDao.listarPorProjeto(con, projeto, true));
    }

    /** RF008 - Histórico de execuções de um caso (mais recente primeiro). */
    public List<Execucao> listarExecucoes(CasoTeste caso) {
        return Banco.usar(con -> execucaoDao.listarPorCaso(con, caso));
    }

    /** Últimas execuções do projeto (mais recente primeiro), para o Painel. */
    public List<Execucao> ultimasExecucoes(Projeto projeto, int limite) {
        return Banco.usar(con -> execucaoDao.listarUltimasDoProjeto(con, projeto, limite));
    }

    /**
     * RF011 - Painel: quantos casos ativos do projeto estão em cada situação,
     * pela última execução de cada caso (view vw_ultima_execucao).
     */
    public Map<ResultadoExecucao, Integer> resumo(Projeto projeto) {
        return Banco.usar(con -> execucaoDao.resumo(con, projeto));
    }
}
