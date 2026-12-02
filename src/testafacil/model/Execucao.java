package testafacil.model;

import java.time.LocalDateTime;

/**
 * Registro de uma rodada de teste: quem executou, quando e qual foi o resultado.
 */
public class Execucao {

    private int id;
    private CasoTeste casoTeste;
    private Usuario testador;
    private ResultadoExecucao resultado;
    private String observacao;
    private LocalDateTime dataHora;
    private Bug bugGerado;

    public Execucao() {
        this.dataHora = LocalDateTime.now();
    }

    public Execucao(CasoTeste casoTeste, Usuario testador, ResultadoExecucao resultado, String observacao) {
        this();
        this.casoTeste = casoTeste;
        this.testador = testador;
        this.resultado = resultado;
        this.observacao = observacao;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public CasoTeste getCasoTeste() { return casoTeste; }
    public void setCasoTeste(CasoTeste casoTeste) { this.casoTeste = casoTeste; }

    public Usuario getTestador() { return testador; }
    public void setTestador(Usuario testador) { this.testador = testador; }

    public ResultadoExecucao getResultado() { return resultado; }
    public void setResultado(ResultadoExecucao resultado) { this.resultado = resultado; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    /**
     * Bug ligado a esta execução (coluna execucao.bug_id): aberto pela falha,
     * ligado a um bug pendente, ou fechado/reaberto no reteste. Null quando não houve bug.
     */
    public Bug getBugGerado() { return bugGerado; }
    public void setBugGerado(Bug bugGerado) { this.bugGerado = bugGerado; }

    /** Duas execuções são a mesma quando têm o mesmo id no banco. */
    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Execucao && id != 0 && id == ((Execucao) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
