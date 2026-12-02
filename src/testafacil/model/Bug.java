package testafacil.model;

import java.time.LocalDateTime;

/**
 * Defeito encontrado. Normalmente nasce de uma execução que falhou,
 * sempre com status ABERTO.
 */
public class Bug {

    private int id;
    private String titulo;
    private String descricao;
    private Prioridade prioridade;
    private StatusBug status;
    private LocalDateTime dataRegistro;
    private Projeto projeto;
    private Execucao execucaoOrigem;
    private Usuario relator;
    private Usuario responsavel;

    public Bug() {
        this.status = StatusBug.ABERTO;
        this.dataRegistro = LocalDateTime.now();
    }

    /**
     * Muda o status respeitando o fluxo do StatusBug.
     * Para entrar em correção o bug precisa de um responsável.
     */
    public void alterarStatus(StatusBug novo) {
        if (!status.podeMudarPara(novo)) {
            throw new IllegalStateException("Não é permitido mudar o BUG-" + id + " de \""
                    + status + "\" para \"" + novo + "\".");
        }
        if (novo == StatusBug.EM_CORRECAO && responsavel == null) {
            throw new IllegalStateException("O BUG-" + id + " precisa de um responsável antes de entrar em correção.");
        }
        this.status = novo;
    }

    /** Parte "Esperado" da descrição gerada a partir da execução. */
    public String getEsperado() {
        return trechoDaDescricao("Esperado: ");
    }

    /** Parte "Obtido" da descrição gerada a partir da execução. */
    public String getObtido() {
        return trechoDaDescricao("Obtido: ");
    }

    private String trechoDaDescricao(String prefixo) {
        if (descricao == null) {
            return "";
        }
        for (String linha : descricao.split("\n")) {
            if (linha.startsWith(prefixo)) {
                return linha.substring(prefixo.length());
            }
        }
        return "";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }

    public StatusBug getStatus() { return status; }
    public void setStatus(StatusBug status) { this.status = status; }

    public LocalDateTime getDataRegistro() { return dataRegistro; }
    public void setDataRegistro(LocalDateTime dataRegistro) { this.dataRegistro = dataRegistro; }

    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }

    public Execucao getExecucaoOrigem() { return execucaoOrigem; }
    public void setExecucaoOrigem(Execucao execucaoOrigem) { this.execucaoOrigem = execucaoOrigem; }

    public Usuario getRelator() { return relator; }
    public void setRelator(Usuario relator) { this.relator = relator; }

    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }

    /** Dois objetos são o mesmo bug quando têm o mesmo id no banco. */
    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Bug && id != 0 && id == ((Bug) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "BUG-" + id + " " + titulo;
    }
}
