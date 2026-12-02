package testafacil.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Pessoa que acessa o sistema.
 */
public class Usuario {

    private int id;
    private String nome;
    private String email;
    private String senhaHash;
    private Perfil perfil;
    private boolean ativo;

    public Usuario() {
        this.ativo = true;
    }

    public Usuario(int id, String nome, String email, String senha, Perfil perfil) {
        this();
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
        definirSenha(senha);
    }

    /** Guarda a senha com hash SHA-256 (nunca em texto puro). */
    public final void definirSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve ter pelo menos 6 caracteres.");
        }
        this.senhaHash = gerarHash(senha);
    }

    /** Usado na tela de login: só usuário ativo com a senha certa entra. */
    public boolean autenticar(String senhaInformada) {
        return ativo && senhaInformada != null && gerarHash(senhaInformada).equals(senhaHash);
    }

    /** Só confere a senha, sem olhar se o usuário está ativo. */
    public boolean senhaConfere(String senhaInformada) {
        return senhaInformada != null && gerarHash(senhaInformada).equals(senhaHash);
    }

    public boolean temPerfil(Perfil p) {
        return perfil == p;
    }

    public static String gerarHash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest(texto.getBytes(StandardCharsets.UTF_8))) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    /** Dois objetos são o mesmo usuário quando têm o mesmo id no banco. */
    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Usuario && id != 0 && id == ((Usuario) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return nome;
    }
}
