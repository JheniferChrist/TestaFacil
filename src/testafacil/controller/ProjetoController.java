package testafacil.controller;

import java.util.List;
import java.util.Map;
import testafacil.dao.ProjetoDAO;
import testafacil.model.Perfil;
import testafacil.model.Projeto;
import testafacil.model.Usuario;

/**
 * Controller da tela "Projetos" (RF003/RF004). Só o Administrador altera projetos.
 * Valida as regras e grava no MySQL pelo ProjetoDAO.
 */
public class ProjetoController {

    private final ProjetoDAO dao = new ProjetoDAO();

    public Projeto cadastrar(String nome, String descricao, Usuario quem) {
        exigirAdmin(quem);
        validar(null, nome, descricao);
        Projeto p = new Projeto(0, nome.trim(), limpar(descricao));
        return Banco.usar(con -> {
            dao.inserir(con, p);
            return p;
        });
    }

    public void atualizar(Projeto projeto, String nome, String descricao, Usuario quem) {
        exigirAdmin(quem);
        validar(projeto, nome, descricao);
        projeto.setNome(nome.trim());
        projeto.setDescricao(limpar(descricao));
        Banco.usar(con -> {
            dao.atualizar(con, projeto);
            return null;
        });
    }

    /** RN08 - Projeto com casos de teste não é excluído: é inativado para manter o histórico. */
    public void alterarAtivo(Projeto projeto, boolean ativo, Usuario quem) {
        exigirAdmin(quem);
        projeto.setAtivo(ativo);
        Banco.usar(con -> {
            dao.atualizar(con, projeto);
            return null;
        });
    }

    /**
     * Lista os projetos em ordem alfabética.
     * @param ativo true = só ativos, false = só inativos, null = todos
     * @param busca parte do nome (null ou vazio = sem filtro)
     */
    public List<Projeto> listar(Boolean ativo, String busca) {
        return Banco.usar(con -> dao.listar(con, ativo, busca));
    }

    /** RF004 - Projetos ativos para o seletor das outras telas. */
    public List<Projeto> listarAtivos() {
        return listar(true, null);
    }

    /** Quantidade de casos de teste por projeto (id do projeto -> quantidade). */
    public Map<Integer, Integer> contarCasosPorProjeto() {
        return Banco.usar(dao::contarCasosPorProjeto);
    }

    private void validar(Projeto atual, String nome, String descricao) {
        Projeto mesmoNome = ValidacaoException.vazio(nome) ? null
                : Banco.usar(con -> dao.buscarPorNome(con, nome.trim()));
        new ValidacaoException.Coletor()
                .exigir(!ValidacaoException.vazio(nome), "nome", "Informe o nome do projeto.")
                .exigir(nome == null || nome.trim().length() <= 60, "nome", "O nome pode ter até 60 caracteres.")
                .exigir(mesmoNome == null || mesmoNome.equals(atual), "nome", "Já existe um projeto com esse nome.")
                .exigir(descricao == null || descricao.length() <= 255, "descricao", "A descrição pode ter até 255 caracteres.")
                .lancarSeHouver();
    }

    private void exigirAdmin(Usuario quem) {
        if (quem == null || !quem.temPerfil(Perfil.ADMINISTRADOR)) {
            throw new IllegalStateException("Só o Administrador cadastra e altera projetos.");
        }
    }

    private static String limpar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
