package testafacil.model;

/**
 * Sistema que está sendo testado (ex.: "Loja Virtual", "App Mobile").
 */
public class Projeto {

    private int id;
    private String nome;
    private String descricao;
    private boolean ativo;

    public Projeto() {
        this.ativo = true;
    }

    public Projeto(int id, String nome, String descricao) {
        this();
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    /** Projeto inativo não recebe novos casos de teste nem execuções. */
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    /** Dois objetos são o mesmo projeto quando têm o mesmo id no banco. */
    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Projeto && id != 0 && id == ((Projeto) o).id;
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
