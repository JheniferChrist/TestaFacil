package testafacil.model;

/**
 * Situação do bug. Fluxo permitido:
 * ABERTO -> EM_CORRECAO -> RESOLVIDO -> FECHADO
 * e um bug RESOLVIDO pode voltar para ABERTO (reaberto no reteste).
 */
public enum StatusBug {
    ABERTO("Aberto"),
    EM_CORRECAO("Em Correção"),
    RESOLVIDO("Resolvido"),
    FECHADO("Fechado");

    private final String descricao;

    StatusBug(String descricao) {
        this.descricao = descricao;
    }

    /** Indica se a mudança deste status para o novo é permitida. */
    public boolean podeMudarPara(StatusBug novo) {
        switch (this) {
            case ABERTO:
                return novo == EM_CORRECAO;
            case EM_CORRECAO:
                return novo == RESOLVIDO;
            case RESOLVIDO:
                return novo == FECHADO || novo == ABERTO;
            default:
                return false; // FECHADO é definitivo
        }
    }

    @Override
    public String toString() {
        return descricao;
    }
}
