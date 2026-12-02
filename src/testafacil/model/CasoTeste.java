package testafacil.model;

/**
 * Caso de teste: o que testar, como testar e o que se espera como resultado.
 */
public class CasoTeste {

    private int id;
    private String codigo;            // gerado pelo sistema: CT-001, CT-002...
    private String titulo;
    private String preCondicao;
    private String passos;
    private String resultadoEsperado;
    private Prioridade prioridade;
    private Projeto projeto;
    private Usuario autor;
    private boolean ativo;

    public CasoTeste() {
        this.ativo = true;
        this.prioridade = Prioridade.MEDIA;
    }

    public CasoTeste(String titulo, String preCondicao, String passos, String resultadoEsperado,
                     Prioridade prioridade, Projeto projeto, Usuario autor) {
        this();
        this.titulo = titulo;
        this.preCondicao = preCondicao;
        this.passos = passos;
        this.resultadoEsperado = resultadoEsperado;
        this.prioridade = prioridade;
        this.projeto = projeto;
        this.autor = autor;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getPreCondicao() { return preCondicao; }
    public void setPreCondicao(String preCondicao) { this.preCondicao = preCondicao; }

    public String getPassos() { return passos; }
    public void setPassos(String passos) { this.passos = passos; }

    public String getResultadoEsperado() { return resultadoEsperado; }
    public void setResultadoEsperado(String resultadoEsperado) { this.resultadoEsperado = resultadoEsperado; }

    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }

    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }

    public Usuario getAutor() { return autor; }
    public void setAutor(Usuario autor) { this.autor = autor; }

    /** Caso inativo não pode mais ser executado. */
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    /** Dois objetos são o mesmo caso quando têm o mesmo id no banco. */
    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof CasoTeste && id != 0 && id == ((CasoTeste) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return codigo + " " + titulo;
    }
}
