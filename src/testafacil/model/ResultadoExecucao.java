package testafacil.model;

/**
 * Resultado de uma execução de caso de teste.
 */
public enum ResultadoExecucao {
    PASSOU("Passou"),
    FALHOU("Falhou"),
    BLOQUEADO("Bloqueado");

    private final String descricao;

    ResultadoExecucao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
