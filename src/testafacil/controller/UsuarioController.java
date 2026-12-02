package testafacil.controller;

import java.util.List;
import java.util.regex.Pattern;
import testafacil.dao.UsuarioDAO;
import testafacil.model.Perfil;
import testafacil.model.Usuario;

/**
 * Controller do login (RF001) e da tela "Usuários" (RF002).
 * Valida as regras e grava no MySQL pelo UsuarioDAO.
 */
public class UsuarioController {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UsuarioDAO dao = new UsuarioDAO();

    /**
     * RF001 - Login. A mensagem de erro não diz se o problema é o e-mail ou a senha,
     * para não revelar quais e-mails existem no sistema.
     */
    public Usuario autenticar(String email, String senha) {
        new ValidacaoException.Coletor()
                .exigir(!ValidacaoException.vazio(email), "email", "Informe o e-mail.")
                .exigir(senha != null && !senha.isEmpty(), "senha", "Informe a senha.")
                .lancarSeHouver();
        Usuario u = buscarPorEmail(email);
        if (u == null || !u.senhaConfere(senha)) {
            throw new IllegalArgumentException("E-mail ou senha incorretos. Confira e tente de novo.");
        }
        if (!u.isAtivo()) {
            throw new IllegalStateException("Este usuário está inativo. Fale com o administrador do sistema.");
        }
        return u;
    }

    /** RF002 - Cadastro de usuário (só Administrador). */
    public Usuario cadastrar(String nome, String email, Perfil perfil, String senha, String confirmacao, Usuario quem) {
        exigirAdmin(quem);
        validar(null, nome, email, perfil);
        validarSenha(senha, confirmacao, true);
        Usuario u = new Usuario(0, nome.trim(), email.trim().toLowerCase(), senha, perfil);
        Banco.usar(con -> {
            dao.inserir(con, u);
            return u;
        });
        return u;
    }

    /** RF002 - Edição. Senha em branco = mantém a senha atual. */
    public void atualizar(Usuario u, String nome, String email, Perfil perfil, String senha, String confirmacao,
                          Usuario quem) {
        exigirAdmin(quem);
        validar(u, nome, email, perfil);
        boolean trocarSenha = senha != null && !senha.isEmpty() || confirmacao != null && !confirmacao.isEmpty();
        if (trocarSenha) {
            validarSenha(senha, confirmacao, false);
        }
        if (u.equals(quem) && perfil != Perfil.ADMINISTRADOR) {
            throw new IllegalStateException("Você não pode tirar o seu próprio perfil de Administrador.");
        }
        u.setNome(nome.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setPerfil(perfil);
        if (trocarSenha) {
            u.definirSenha(senha);
        }
        Banco.usar(con -> {
            dao.atualizar(con, u);
            return null;
        });
    }

    /** RN08 - Usuário com registros não é excluído: é inativado e não consegue mais entrar. */
    public void alterarAtivo(Usuario u, boolean ativo, Usuario quem) {
        exigirAdmin(quem);
        if (!ativo && u.equals(quem)) {
            throw new IllegalStateException("Você não pode inativar o seu próprio usuário.");
        }
        u.setAtivo(ativo);
        Banco.usar(con -> {
            dao.atualizar(con, u);
            return null;
        });
    }

    public List<Usuario> listar() {
        return Banco.usar(dao::listar);
    }

    /** Desenvolvedores que podem receber bugs (RN06). */
    public List<Usuario> listarDesenvolvedoresAtivos() {
        return Banco.usar(dao::listarDesenvolvedoresAtivos);
    }

    public Usuario buscarPorEmail(String email) {
        if (email == null) {
            return null;
        }
        return Banco.usar(con -> dao.buscarPorEmail(con, email.trim()));
    }

    /** RN09 - E-mail único; a senha é validada em validarSenha (mínimo 6 caracteres). */
    private void validar(Usuario atual, String nome, String email, Perfil perfil) {
        boolean emailValido = !ValidacaoException.vazio(email) && EMAIL.matcher(email.trim()).matches();
        Usuario mesmoEmail = emailValido ? buscarPorEmail(email) : null;
        new ValidacaoException.Coletor()
                .exigir(!ValidacaoException.vazio(nome), "nome", "Informe o nome completo.")
                .exigir(nome == null || nome.trim().length() <= 80, "nome", "O nome pode ter até 80 caracteres.")
                .exigir(!ValidacaoException.vazio(email), "email", "Informe o e-mail.")
                .exigir(ValidacaoException.vazio(email) || emailValido, "email",
                        "Digite um e-mail válido, como nome@empresa.com.")
                .exigir(email == null || email.trim().length() <= 100, "email", "O e-mail pode ter até 100 caracteres.")
                .exigir(mesmoEmail == null || mesmoEmail.equals(atual), "email", "Este e-mail já está cadastrado.")
                .exigir(perfil != null, "perfil", "Escolha o perfil.")
                .lancarSeHouver();
    }

    private void validarSenha(String senha, String confirmacao, boolean obrigatoria) {
        new ValidacaoException.Coletor()
                .exigir(!obrigatoria || senha != null && !senha.isEmpty(), "senha", "Informe a senha.")
                .exigir(senha == null || senha.isEmpty() || senha.length() >= 6, "senha",
                        "A senha deve ter pelo menos 6 caracteres.")
                .exigir(senha == null || senha.equals(confirmacao), "confirmacao", "As senhas não são iguais.")
                .lancarSeHouver();
    }

    private void exigirAdmin(Usuario quem) {
        if (quem == null || !quem.temPerfil(Perfil.ADMINISTRADOR)) {
            throw new IllegalStateException("Só o Administrador cadastra e altera usuários.");
        }
    }
}
